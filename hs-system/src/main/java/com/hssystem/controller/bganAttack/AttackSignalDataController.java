package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bganAttack.AttackSignalDataDTO;
import com.hssystem.model.bganAttack.AttackSignalData;
import com.hssystem.service.bganAttack.AttackSignalDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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
@RequestMapping("/bgan_attack/attack_signal_data")
@Api(tags = "攻击信号数据")
@Slf4j
public class AttackSignalDataController {
    @Resource
    private AttackSignalDataService service;

    @PostMapping("insert")
    @ApiOperation(value = "新增攻击信号数据")
    @OperatorLogAnnotation(value = "新增攻击信号数据")
    public CommonResult<AttackSignalData> insert(@RequestBody AttackSignalData attackSignalData){
        return CommonResult.success(service.insert(attackSignalData));
    }

    @GetMapping("getByTaskId")
    @ApiOperation(value = "根据TaskId获取攻击信号数据列表")
    public CommonResult<List<AttackSignalData>> getByTaskId(AttackSignalDataDTO dto){
        return CommonResult.success(service.getByTaskId(dto));
    }

}

