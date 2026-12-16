package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.minio.service.MinioService;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bgan.MessageQueryDTO;
import com.hssystem.dto.bgan.MessageViewDTO;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.mapper.bgan.MessageViewMapper;
import com.hssystem.model.bgan.Ip;
import com.hssystem.model.bgan.MessageView;
import com.hssystem.model.bgan.Sms;
import com.hssystem.model.bgan.Speech;
import com.hssystem.model.bganAttack.SignalDataAll;
import com.hssystem.service.bgan.IpService;
import com.hssystem.service.bgan.MessageViewService;
import com.hssystem.utils.ExcelUtils;
import com.hssystem.utils.HttpResponseUtils;
import com.hssystem.utils.StringUtils;
import com.hssystem.service.bgan.SmsService;
import com.hssystem.service.bgan.SpeechService;
import com.hssystem.utils.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.RedisConstants.*;

/**
 * <p>
 * VIEW 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-13
 */
@Service
@Slf4j
public class MessageViewServiceImpl extends ServiceImpl<MessageViewMapper, MessageView> implements MessageViewService {

    @Resource
    private MessageViewMapper mapper;

    @Resource
    private RedisCache redisCache;
    @Resource
    private MessageViewMapper messageViewMapper;
    @Resource
    private IpService ipService;
    @Resource
    private SmsService smsService;
    @Resource
    private SpeechService speechService;
    @Resource
    private MinioService minioService;

    @Value("${upload.location}")
    public String location;


    @Override
    public IPage<MessageView> getMessagePage(MessageViewDTO dto) {
        Page<MessageView> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<MessageView> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(MessageView::getCreateTime);
        if (StringUtils.isNotEmpty(dto.getImsi())) wrapper.like(MessageView::getImsi, dto.getImsi());
        if (StringUtils.isNotEmpty(dto.getPdpAddress())) wrapper.like(MessageView::getPdpAddress, dto.getPdpAddress());
        if (StringUtils.isNotEmpty(dto.getStartTime()) && StringUtils.isNotEmpty(dto.getEndTime())) {
            wrapper.ge(MessageView::getStartTime, dto.getStartTime());
            wrapper.le(MessageView::getStartTime, dto.getEndTime());
        }
        if (StringUtils.isNotNull(dto.getStartDuration()) && dto.getStartDuration() >= 0 && StringUtils.isNotNull(dto.getEndDuration()) && dto.getEndDuration() > 0) {
            wrapper.ge(MessageView::getVoiceDuration, dto.getStartDuration());
            wrapper.le(MessageView::getVoiceDuration, dto.getEndDuration());
        }
        if (dto.getServiceCode().size() == 1) wrapper.eq(MessageView::getServiceCode, dto.getServiceCode().get(0));
        else if (dto.getServiceCode().size() > 1)wrapper.in(MessageView::getServiceCode,dto.getServiceCode());
        if (dto.getCallDirection().size() == 1) wrapper.eq(MessageView::getCallDirection, dto.getCallDirection().get(0));
        else if (dto.getCallDirection().size() > 1)wrapper.in(MessageView::getCallDirection,dto.getCallDirection());
        if (StringUtils.isNotEmpty(dto.getCalledNumber())) wrapper.like(MessageView::getCalledNumber, dto.getCalledNumber());
        if (StringUtils.isNotEmpty(dto.getCallerNumber())) wrapper.like(MessageView::getCallerNumber, dto.getCallerNumber());
        if (StringUtils.isNotEmpty(dto.getImei())) wrapper.like(MessageView::getImei, dto.getImei());
        wrapper.like(StringUtils.isNotEmpty(dto.getPtmsi()),MessageView::getPtmsi,dto.getPtmsi());

        // 波束号集合查询
        wrapper.in(Objects.nonNull(dto.getSpotBeamIdList()) && dto.getSpotBeamIdList().size() > 0,
                MessageView::getSpotBeamId, dto.getSpotBeamIdList());
        return mapper.selectPage(page, wrapper);
    }

    @Override
    public List<MessageView> getMessageList() {
        return redisCache.getMultiCacheObject(REDIS_MESSAGE_DATA_LIST);
    }

    /**
     * 查询波束号分组集合
     *
     * @param queryDTO
     * @return
     */
    public List<Integer> selectSpotBeamIdList(TimeQueryDTO queryDTO) {
        return baseMapper.selectSpotBeamIdList(queryDTO)
                .stream()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public void downloadMessage(List<MessageQueryDTO> messageQueryDTOS, HttpServletResponse response) {

        String DateUrl = DateFormatUtils.format(new Date(), "yyyyMMddHHmmss");
        String url = location + File.separator + "minio" + File.separator + DateUrl + File.separator;
        String urlZip = url + DateUrl + ".zip";
        File file = new File(url);
        if (!file.exists()) {
            file.mkdirs();
        }
        List<String> filePathList = new ArrayList<>();
        // 话音、ip、短消息
        String speech = "speech", ip = "ip", sms = "sms";
        Map<String, List<MessageQueryDTO>> messageMap = new HashMap<>();

        messageQueryDTOS.forEach(item -> {
            Integer code = item.getServiceCode();
            List<MessageQueryDTO> messages = new ArrayList<>();
            String key = null;
            if (code == 1 || code == 2 || code == 3 || code == 4 || code == 8) {
                key = speech;
            } else if (code == 5) {
                key = ip;
            } else if (code == 6 || code == 7) {
                key = sms;
            }
            if (messageMap.containsKey(key)) {
                messages = messageMap.get(key);
            }
            messages.add(item);
            messageMap.put(key, messages);
        });

        messageMap.forEach((k, v) -> {
            List<Long> ids = v.stream().map(MessageQueryDTO::getId).collect(Collectors.toList());
            if (speech.equals(k)) {
                // 话音
                List<Speech> speechList = speechService.selectByIds(ids);
                //
                ExcelUtils.creatExcel(speechList, speech, url);
                List<String> fwpFilePathList = speechList.stream().filter(item -> StringUtils.isNotEmpty(item.getFwdFilePath())).map(Speech::getFwdFilePath).collect(Collectors.toList());
                filePathList.addAll(fwpFilePathList);
                List<String> retFilePathList = speechList.stream().filter(item -> StringUtils.isNotEmpty(item.getRetFilePath())).map(Speech::getRetFilePath).collect(Collectors.toList());
                filePathList.addAll(retFilePathList);
                List<String> processFilePathList = speechList.stream().filter(item -> StringUtils.isNotEmpty(item.getProcessFilePath())).map(Speech::getProcessFilePath).collect(Collectors.toList());
                filePathList.addAll(processFilePathList);
            } else if (ip.equals(k)) {
                // ip
                List<Ip> ipList = ipService.selectByIds(ids);
                ExcelUtils.creatExcel(ipList, ip, url);
                List<String> fwpFilePathList = ipList.stream().filter(item -> StringUtils.isNotEmpty(item.getFwdFilePath())).map(Ip::getFwdFilePath).collect(Collectors.toList());
                filePathList.addAll(fwpFilePathList);
                List<String> retFilePathList = ipList.stream().filter(item -> StringUtils.isNotEmpty(item.getRetFilePath())).map(Ip::getRetFilePath).collect(Collectors.toList());
                filePathList.addAll(retFilePathList);
                List<String> processFwdFilePathList = ipList.stream().filter(item -> StringUtils.isNotEmpty(item.getProcessFwdFilePath())).map(Ip::getProcessFwdFilePath).collect(Collectors.toList());
                filePathList.addAll(processFwdFilePathList);
                List<String> processRetFilePathList = ipList.stream().filter(item -> StringUtils.isNotEmpty(item.getProcessRetFilePath())).map(Ip::getProcessRetFilePath).collect(Collectors.toList());
                filePathList.addAll(processRetFilePathList);
            } else if (sms.equals(k)) {
                // 短消息
                List<Sms> smsList = smsService.selectByIds(ids);
                ExcelUtils.creatExcel(smsList, sms, url);
            }
        });

        try {
            // 下载文件
            minioService.downloadFile(filePathList, url);
            // 压缩文件
            FileUtil.toZip(url, urlZip);
            // 返回ZIP文件流数据
            HttpResponseUtils.backZipStream(response, "message", urlZip);
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            // 删除文件
            FileUtil.deleteFile(file);
        }
    }

}
