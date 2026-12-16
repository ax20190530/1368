package com.hssystem.service.sysUser.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.common.constant.KafkaConstants;
import com.hssystem.common.enums.PayloadType;
import com.hssystem.common.kafka.model.ControlChannel;
import com.hssystem.common.kafka.model.FPGAChannelConfigVO;
import com.hssystem.common.kafka.service.ProducerService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.common.socket.SocketService;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.model.sysUser.BatData;
import com.hssystem.model.sysUser.CommandBatData;
import com.hssystem.model.sysUser.SysFpgaChannelConfig;
import com.hssystem.mapper.sysUser.SysFpgaChannelConfigMapper;
import com.hssystem.service.bgan.SpotBeamConfService;
import com.hssystem.service.bgan.impl.SpotBeamInfoServiceImpl;
import com.hssystem.service.sysUser.SysFpgaChannelConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import com.hssystem.vo.system.ChannelInfoVO;
import com.hssystem.vo.system.FPGAProcessInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.KafkaConstants.ATTACK_RUNNER;
import static com.hssystem.common.constant.RedisConstants.COMMAND_CHANNEL_INFO;
import static com.hssystem.common.constant.SocketConstants.*;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-30
 */
@Slf4j
@Service
@DS(DataSourceConstants.SYS_USER)
public class SysFpgaChannelConfigServiceImpl extends ServiceImpl<SysFpgaChannelConfigMapper, SysFpgaChannelConfig> implements SysFpgaChannelConfigService {

    @Resource
    private SocketService socketService;

    @Resource
    private ProducerService producerService;

    @Resource
    private SpotBeamConfService spotBeamConfService;

    @Resource
    private RedisCache redisCache;

    @Autowired
    private SpotBeamInfoServiceImpl spotBeamInfoService;

    private Map<Integer, ControlChannel> channelInfoMap = new HashMap<>();

    /**
     * 保存上传数据
     *
     * @param fpgaProcessInfoVO
     */
    public void saveByFpgaProcessInfo(FPGAProcessInfoVO fpgaProcessInfoVO) {
        SysFpgaChannelConfig item = new SysFpgaChannelConfig();
        item.setName(fpgaProcessInfoVO.getName());
        item.setFpgaProcessInfo(JSONObject.toJSONString(fpgaProcessInfoVO));
        item.setDetails(fpgaProcessInfoVO.getDetails());
        item.setVersion(fpgaProcessInfoVO.getVersion());
        item.setIsUse(0);
        item.setDeleteFlag(0);
        baseMapper.insert(item);
    }

    // 设置启用
    @Transactional(rollbackFor = Exception.class)
    public void saveIsUseByTure(Integer id) {
        // 更改启用
        baseMapper.setIsUseTrueById(id);
    }

    public List<SysFpgaChannelConfig> selectList() {
        LambdaQueryWrapper<SysFpgaChannelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFpgaChannelConfig::getDeleteFlag, 0);
        wrapper.orderByDesc(SysFpgaChannelConfig::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void delFPGAChannelConfigById(Integer id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void loadFPGAProcess(FPGAProcessInfoVO fpgaProcessInfoVO) {
        CommandBatData commandBatData = new CommandBatData(socketService.getCommandNum(), fpgaProcessInfoVO.getId(), fpgaProcessInfoVO.getName());
        socketService.writeSocket(commandBatData.toByteArray());
    }

    @Override
    public void handleFPGAProcess(BatData batData) {
        if (BAT_ISSUE_RESULT_ERROR.equals(batData.getCommandResult())) {
            sendStringMessageAll(sendJsonToString(BAT_ISSUE_RESULT_WS_TYPE, batData, "error", batData.getFileName() + ":BAT文件替换反馈结果失败"), false);
            return;
        }
        if (BAT_ISSUE_RESULT_SUCCESS.equals(batData.getCommandResult())) {
            sendStringMessageAll(sendJsonToString(BAT_ISSUE_RESULT_WS_TYPE, batData, "success", batData.getFileName() + ":BAT文件替换反馈结果成功"), false);

            SysFpgaChannelConfig config = baseMapper.selectById(batData.getFileId());
            FPGAChannelConfigVO fpgaChannelConfigVO = channelConfigToChannelInfo(config);
//            FPGAProcessInfoVO processInfoVO = JSONObject.parseObject(config.getFpgaProcessInfo(), FPGAProcessInfoVO.class);
//
//            FPGAChannelConfigVO fpgaChannelConfigVO = convertingXmlData(processInfoVO.getChannelList());
            try {
                producerService.publishCommand(KafkaConstants.TOPIC_COMMAND, KafkaConstants.FPGA_COMMAND_KEY, PayloadType.B_CMD_FPGA_CONFIG, fpgaChannelConfigVO);
            } catch (Exception e) {
                throw new RuntimeException("下发通道设置到Kafka异常！");
            }

        }
    }

    /**
     * 根据通道配置信息读取详细的通道类型数量
     *
     * @param config
     * @return
     */
    private FPGAChannelConfigVO channelConfigToChannelInfo(SysFpgaChannelConfig config) {
        FPGAProcessInfoVO processInfoVO = JSONObject.parseObject(config.getFpgaProcessInfo(), FPGAProcessInfoVO.class);
        return convertingXmlData(processInfoVO.getChannelList());
    }

    private FPGAChannelConfigVO convertingXmlData(List<ChannelInfoVO> channelInfoVOS) {
        FPGAChannelConfigVO fpgaChannelConfigVO = new FPGAChannelConfigVO();
        for (ChannelInfoVO channelInfoVO : channelInfoVOS) {
            if (channelInfoVO.getType().equals("Global"))
                fpgaChannelConfigVO.setMaxRecvGlobalFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("FwdRegion"))
                fpgaChannelConfigVO.setMaxRecvFwdRegionalFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("FwdNarrow"))
                fpgaChannelConfigVO.setMaxRecvFwdNarrowFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("RetRegion"))
                fpgaChannelConfigVO.setMaxRecvRetRegionalFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("RetNarrow"))
                fpgaChannelConfigVO.setMaxRecvRetNarrowFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("RetSBB"))
                fpgaChannelConfigVO.setMaxRecvRetNarrowSBBFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("RetHDR"))
                fpgaChannelConfigVO.setMaxRecvRetHDRFPGAChannelNum(channelInfoVO.getCount());
            else if (channelInfoVO.getType().equals("fft")) fpgaChannelConfigVO.setFft(channelInfoVO.getCount());
        }
        return fpgaChannelConfigVO;
    }


    private SysFpgaChannelConfig getIssueChannel() {
        LambdaQueryWrapper<SysFpgaChannelConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFpgaChannelConfig::getIsUse, 1);
        wrapper.eq(SysFpgaChannelConfig::getDeleteFlag, 0);
        return baseMapper.selectOne(wrapper);
    }


    private void initChannel() {
        // 查询正在启用的通道配置
        SysFpgaChannelConfig issueChannel = getIssueChannel();
        FPGAChannelConfigVO fpgaChannelConfigVO = channelConfigToChannelInfo(issueChannel);
        // 全球
        Integer globalChannelNum = fpgaChannelConfigVO.getMaxRecvGlobalFPGAChannelNum();
        // 前向区域
        Integer fwdRegionalChannelNum = fpgaChannelConfigVO.getMaxRecvFwdRegionalFPGAChannelNum();
        // 前向窄点
        Integer fwdNarrowChannelNum = fpgaChannelConfigVO.getMaxRecvFwdNarrowFPGAChannelNum();
        // 反向区域
        Integer retRegionalChannelNum = fpgaChannelConfigVO.getMaxRecvRetRegionalFPGAChannelNum();
        // 反向窄点
        Integer retNarrowChannelNum = fpgaChannelConfigVO.getMaxRecvRetNarrowFPGAChannelNum();

        int num = globalChannelNum + fwdRegionalChannelNum + fwdNarrowChannelNum + retRegionalChannelNum + retNarrowChannelNum;

        for (int i = 0; i < num; i++) {
            ControlChannel controlChannel = new ControlChannel();
            controlChannel.setChannalNo(i);
            if (i < globalChannelNum) {
                controlChannel.setBearType(12);
            } else if (i < globalChannelNum + fwdRegionalChannelNum) {
                controlChannel.setBearType(13);
            } else if (i < globalChannelNum + fwdRegionalChannelNum + fwdNarrowChannelNum) {
                controlChannel.setBearType(15);
            } else if (i < globalChannelNum + fwdRegionalChannelNum + fwdNarrowChannelNum + retRegionalChannelNum) {
                controlChannel.setBearType(0);
            } else {
                controlChannel.setBearType(1);
            }

            channelInfoMap.put(i, controlChannel);
        }
    }

    /**
     * 根据频点、波束进行通道控守
     *
     * @param freq
     * @param spotBeamId
     */
    @Override
    public void managerChannel(Integer freq, Integer spotBeamId) {
        if (freq == null || spotBeamId == null){
            return;
        }
        // 获取当前控守的区域、窄点的前向频点，判断当前频点属于前向区域还是前向窄点，通过波束类型、频点、进行对应的通道类型控守
        // 查询控守信息
        SpotBeamConfVO spotBeamConf = spotBeamConfService.getSpotBeamConf();
        // 获取控守的通道类型
        SpotBeamInfo spotBeamInfo = spotBeamInfoService.getSpotBeamInfo(new SpotBeamInfoDTO(spotBeamConf.getSatelliteId(), spotBeamConf.getSystemType(), spotBeamId));

        if (Objects.isNull(spotBeamInfo) || (Objects.nonNull(spotBeamInfo.getFwdFreq()) && !spotBeamInfo.getFwdFreq().contains(freq.toString()))) {
            // 波束未知或者频率已存在控守
            return;
        }

        // 根据波束类型筛选可以控守的通道号
        String channelListStr = redisCache.getCacheObject(COMMAND_CHANNEL_INFO);
        List<ControlChannel> channels = JSONArray.parseArray(channelListStr, ControlChannel.class);

        List<ControlChannel> collectList = null;
        if (spotBeamInfo.getBeamType() == 1) {
            // 前向区域
            collectList = channels.stream().filter(item -> item.getBearType() == 13).collect(Collectors.toList());
        } else {
            // 前向窄点
            collectList = channels.stream().filter(item -> item.getBearType() == 15).collect(Collectors.toList());
        }


        List<ControlChannel> freqChannelList = collectList.stream().filter(item -> item.getFrequency() == 0).collect(Collectors.toList());
        ControlChannel controlChannel;
        if (freqChannelList.size() > 0){
            // 取其中一条进行控守
            controlChannel = freqChannelList.get(0);
        } else {
            controlChannel = collectList.stream().max(Comparator.comparing(ControlChannel::getPriority)).orElse(null);
        }
        assert controlChannel != null;
        controlChannel.setFrequency(freq);
        producerService.commandControlChannel(controlChannel);

    }
}
