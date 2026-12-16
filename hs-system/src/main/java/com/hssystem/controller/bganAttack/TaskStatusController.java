package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bganAttack.TaskStatus;
import com.hssystem.service.bganAttack.TaskStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-20
 */
@RestController
@RequestMapping("/bgan_attack/task_status")
@Slf4j
@Api(tags = "攻击状态参照表")
public class TaskStatusController {

    @Resource
    private TaskStatusService service;

    @GetMapping("/getList")
    @ApiOperation(value = "查询所有攻击状态参照表")
    public CommonResult<List<TaskStatus>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getTaskStatusByStatus")
    @ApiOperation(value = "根据status值获取状态")
    public CommonResult<String> getTaskStatusByStatus(Integer status){
        return CommonResult.success(service.getStatus(status));
    }

}

