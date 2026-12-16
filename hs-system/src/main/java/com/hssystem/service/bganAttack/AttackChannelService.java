package com.hssystem.service.bganAttack;

import com.hssystem.dto.bganAttack.AttackChannelDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.model.bganAttack.AttackChannel;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.bganAttack.AttackChannelVO;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2025-03-06
 */
public interface AttackChannelService extends IService<AttackChannel> {

    Integer getChannelNo();

    AttackChannelVO updateByChannelNo(AttackChannel channel);

    List<AttackChannelVO> getVoList();

    Integer getChannelNoByTaskId(String taskId);

    void clearChannel();

    void sendChannel();

    AttackChannel getByChannelNo(Integer channelNo);

    void isCheckChannel(SaveOrEditTaskDTO dto);

}
