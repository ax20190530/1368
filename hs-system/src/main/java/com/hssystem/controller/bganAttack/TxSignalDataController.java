package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bganAttack.TxSignalDataDTO;
import com.hssystem.model.bganAttack.TxSignalData;
import com.hssystem.service.bganAttack.TxSignalDataService;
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
@RequestMapping("/bgan_attack/signal_data")
@Api(tags = "信号数据")
@Slf4j
public class TxSignalDataController {

    @Resource
    private TxSignalDataService service;

    @PostMapping("insert")
    @ApiOperation(value = "新增攻击信令数据")
    public CommonResult<TxSignalData> insert(@RequestBody TxSignalData txSignalData){
        return CommonResult.success(service.insert(txSignalData));
    }

    @GetMapping("getByTaskId")
    @ApiOperation(value = "根据TaskId获取攻击信令数据列表")
    public CommonResult<List<TxSignalData>> getByTaskId(String taskId){
        return CommonResult.success(service.getByTaskId(taskId));
    }

    @GetMapping("getList")
    @ApiOperation(value = "获取攻击信令数据列表")
    public CommonResult<List<TxSignalData>> getList(){
        return CommonResult.success(service.getList());
    }
}

