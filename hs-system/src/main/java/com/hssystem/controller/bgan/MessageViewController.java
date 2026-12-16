package com.hssystem.controller.bgan;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.MessageQueryDTO;
import com.hssystem.dto.bgan.MessageViewDTO;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bgan.MessageView;
import com.hssystem.service.bgan.MessageViewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * VIEW 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-03-13
 */
@RestController
@RequestMapping("/bgan/message_view")
@Api(tags = "1-26历史报文视图(message_view")
@ApiSort(26)
@Slf4j
public class MessageViewController {


    @Resource
    private MessageViewService messageViewService;

    @PostMapping("/getMessagePage")
    @ApiOperation(value = "分页模糊排序查询")
    public CommonResult<IPage<MessageView>> getMessagePage(@RequestBody MessageViewDTO messageViewDTO){
        return CommonResult.success(messageViewService.getMessagePage(messageViewDTO));
    }

    @GetMapping("/selectSpotBeamIdList")
    @ApiOperation(value = "查询报文波束号集合")
    public CommonResult<List<Integer>> selectSpotBeamIdList(TimeQueryDTO queryDTO){
        return CommonResult.success(messageViewService.selectSpotBeamIdList(queryDTO));
    }

    @GetMapping("/getMessageList")
    @ApiOperation(value = "获取Redis内的报文数据（30min）")
    public CommonResult<List<MessageView>> getMessageList(){
        return CommonResult.success(messageViewService.getMessageList());
    }


    @PostMapping("/downloadMessage")
    @ApiOperation(value = "批量下载历史报文数据")
    @OperatorLogAnnotation(value = "批量下载历史报文数据")
    public void downloadMessage(@RequestBody List<MessageQueryDTO> messageQueryDTOS, HttpServletResponse response){
        messageViewService.downloadMessage(messageQueryDTOS,response);
    }

}

