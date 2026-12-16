package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bganAttack.TaskProcessEval;
import com.hssystem.service.bganAttack.TaskProcessEvalService;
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
 * @since 2024-07-23
 */
@RestController
@RequestMapping("/bgan_attack/task_process_eval")
@Slf4j
@Api(tags = "攻击评估节点")
public class TaskProcessEvalController {

    @Resource
    private TaskProcessEvalService service;

    @GetMapping("/getByTaskId")
    @ApiOperation(value = "获取攻击评估节点列表")
    public CommonResult<List<TaskProcessEval>> getByTaskId(String taskId,Integer source){
        return CommonResult.success(service.getByTaskId(taskId,source));
    }

}

