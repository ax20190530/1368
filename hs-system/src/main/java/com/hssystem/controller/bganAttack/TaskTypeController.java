package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bganAttack.TaskType;
import com.hssystem.service.bganAttack.TaskTypeService;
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
 * @since 2024-03-25
 */
@RestController
@RequestMapping("/bgan_attack/task_type")
@Api(tags = "TaskType参照表")
@Slf4j
public class TaskTypeController {

    @Resource
    TaskTypeService service;

    @GetMapping("/getList")
    @ApiOperation(value = "获取所有TaskType参照表")
    public CommonResult<List<TaskType>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getTaskTypeByType")
    @ApiOperation(value = "根据type获取对应类型")
    public CommonResult<String> getTaskTypeByType(Integer type){
        return CommonResult.success(service.getTaskTypeByType(type));
    }

}

