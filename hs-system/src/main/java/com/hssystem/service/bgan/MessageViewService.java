package com.hssystem.service.bgan;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.bgan.MessageQueryDTO;
import com.hssystem.dto.bgan.MessageViewDTO;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bgan.MessageView;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * VIEW 服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-13
 */
public interface MessageViewService extends IService<MessageView> {

    IPage<MessageView> getMessagePage(MessageViewDTO messageViewDTO);

    List<MessageView> getMessageList();

    void downloadMessage(List<MessageQueryDTO> messageQueryDTOS, HttpServletResponse response);

    List<Integer> selectSpotBeamIdList(TimeQueryDTO queryDTO);

}
