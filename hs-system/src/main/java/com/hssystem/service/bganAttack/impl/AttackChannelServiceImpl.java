package com.hssystem.service.bganAttack.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hssystem.common.enums.TaskStatusEnum;
import com.hssystem.common.exception.BusinessException;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bganAttack.AttackChannelDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.model.bganAttack.AttackChannel;
import com.hssystem.mapper.bganAttack.AttackChannelMapper;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.dto.bganAttack.AttackChannelDTO;
import com.hssystem.model.bganAttack.AttackChannel;
import com.hssystem.mapper.bganAttack.AttackChannelMapper;
import com.hssystem.service.bganAttack.AttackChannelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.service.bganAttack.TaskService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bganAttack.AttackChannelVO;
import com.hssystem.vo.bganAttack.TaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.RedisConstants.*;

import static com.hssystem.common.constant.RedisConstants.*;
import static com.hssystem.common.constant.TaskConstants.CHANNEL_STATUS;
import static com.hssystem.common.ws.WsServerEndpoint.sendJsonToString;
import static com.hssystem.common.ws.WsServerEndpoint.sendStringMessageAll;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2025-03-06
 */
@Slf4j
@Service
public class AttackChannelServiceImpl extends ServiceImpl<AttackChannelMapper, AttackChannel> implements AttackChannelService {

    @Resource
    RedisCache redisCache;

    @Resource
    TaskService taskService;

    @Resource
    AttackChannelMapper mapper;

    @Override
    public Integer getChannelNo(){
        List<AttackChannel> list = getList();
        AttackChannel channel = list.stream().filter(c -> Objects.isNull(c.getTaskId())).findFirst().orElse(null);
        if (Objects.isNull(channel))return null;
        return channel.getChannelNo();
    }

    @Override
    public AttackChannelVO updateByChannelNo(AttackChannel channel) {
        if (Objects.isNull(channel.getChannelNo()))return null;
        //结束侦察需要做的处理
        if (Objects.isNull(channel.getTaskId())){
            List<AttackChannelVO> voList = getVoList();
            AttackChannelVO attackChannelVO = voList.stream().filter(vo -> channel.getChannelNo().equals(vo.getChannelNo()) && Objects.nonNull(vo.getTaskDetails())).findFirst().orElse(null);
            if (Objects.nonNull(attackChannelVO)){
                TaskVO taskDetails = attackChannelVO.getTaskDetails();
                Task task = new Task();
                BeanUtils.copyProperties(taskDetails,task);
                task.setFinishTime(new Date());
                task.setStatus(TaskStatusEnum.EXECUTE_FAIL.getKey());
                taskService.endTask(task);
            }
        }
        LambdaUpdateWrapper<AttackChannel> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AttackChannel::getChannelNo,channel.getChannelNo());
        wrapper.set(AttackChannel::getTaskId,channel.getTaskId());
        this.update(wrapper);
        // TODO1
        List<AttackChannel> channels = this.getList();
        channels.stream().filter(c -> channel.getChannelNo().equals(c.getChannelNo()))
                .findFirst()
                .ifPresent(vo -> vo.setTaskId(channel.getTaskId()));
        // TODO1
        sendChannel();
        return this.convertVO(channel);
    }

    @Override
    public List<AttackChannelVO> getVoList() {
        return this.getList().stream().map(this::convertVO).collect(Collectors.toList());
    }

    @Override
    public Integer getChannelNoByTaskId(String taskId) {
        if (StringUtils.isEmpty(taskId))return null;
        List<AttackChannel> list = getList();
        AttackChannel channel = list.stream().filter(c -> taskId.equals(c.getTaskId())).findFirst().orElse(null);
        if (Objects.isNull(channel))return null;
        return channel.getChannelNo();
    }

    @Override
    public void clearChannel() {
        List<AttackChannel> channels = this.getList();
        channels.forEach(channel -> {
            channel.setTaskId(null);
            updateByChannelNo(channel);
        });
    }

    @Override
    public void sendChannel() {
        List<AttackChannelVO> voList = getVoList();
        sendStringMessageAll(sendJsonToString(CHANNEL_STATUS, voList, null, null), false);
    }

    public AttackChannel getByChannelNo(Integer channelNo){
        LambdaQueryWrapper<AttackChannel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AttackChannel::getChannelNo,channelNo);
        return mapper.selectOne(wrapper);
    }

    public List<AttackChannel> getList() {
        QueryWrapper<AttackChannel> wrapper = new QueryWrapper<>();
        List<AttackChannel> channels = mapper.selectList(wrapper);
        return channels;
    }

    public AttackChannelVO convertVO(AttackChannel attackChannel) {
        AttackChannelVO vo = new AttackChannelVO();
        vo.setChannelNo(attackChannel.getChannelNo());
        vo.setTaskId(attackChannel.getTaskId());
        if (StringUtils.isNotEmpty(attackChannel.getTaskId()))vo.setTaskDetails(taskService.getVoByTaskId(attackChannel.getTaskId()));
        return vo;
    }

    @Override
    public void isCheckChannel(SaveOrEditTaskDTO dto){
        if (Objects.isNull(dto.getImsi()) && Objects.isNull(dto.getSpotBeamId()) && Objects.isNull(dto.getTbcnid()))return;
        List<AttackChannelVO> list = getVoList().stream().filter(vo -> Objects.nonNull(vo.getTaskDetails())).collect(Collectors.toList());
        if (Objects.nonNull(dto.getImsi()) && !dto.getImsi().isEmpty()){
            Integer iIndex = IntStream.range(0,list.size())
                    .filter(i -> dto.getImsi().equals(list.get(i).getTaskDetails().getImsi()))
                    .boxed()
                    .findFirst()
                    .orElse(null);
            if (Objects.nonNull(iIndex) && !iIndex.equals(dto.getChannelNo()))throw new BusinessException("IMSI已存在于通道" + iIndex);
        }
        if (Objects.nonNull(dto.getSpotBeamId()) && Objects.nonNull(dto.getTbcnid())){
            Integer tIndex = IntStream.range(0,list.size())
                    .filter(i -> {
                        TaskVO taskDetails = list.get(i).getTaskDetails();
                        String tbcnid = taskDetails.getTbcnid();
                        Integer spotBeamId = taskDetails.getSpotBeamId();
                        Set<String> oList = new HashSet<>(Arrays.asList(tbcnid.split(",")));
                        Set<String> nList = new HashSet<>(Arrays.asList(dto.getTbcnid().split(",")));
                        oList.retainAll(nList);
                        return !oList.isEmpty() && dto.getSpotBeamId().equals(spotBeamId);
                    })
                    .boxed()
                    .findFirst()
                    .orElse(null);
            if (Objects.nonNull(tIndex) && !tIndex.equals(dto.getChannelNo()))throw new BusinessException("tbcnid、波束号已存在于通道" + tIndex);
        }
    }

}
