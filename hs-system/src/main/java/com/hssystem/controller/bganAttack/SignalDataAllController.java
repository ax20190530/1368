package com.hssystem.controller.bganAttack;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.dto.bganAttack.SignalDataAllQueryDTO;
import com.hssystem.model.bganAttack.SignalDataAll;
import com.hssystem.service.bganAttack.SignalDataAllService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * VIEW 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-11-01
 */
@RestController
@RequestMapping("/signal-data-all")
@Api(tags = "通信信令接口管理")
public class SignalDataAllController {


    @Resource
    private SignalDataAllService service;


    @PostMapping("/page")
    @ApiOperation(value = "分页查询")
    @OperatorLogAnnotation(value = "通信信令接口管理分页查询")
    public CommonResult<IPage<SignalDataAll>> getSignalPage(@RequestBody SignalDataAllQueryDTO queryDTO){
        return CommonResult.success(service.page(queryDTO));
    }

    @GetMapping("/selectSpotBeamIdList")
    @ApiOperation(value = "查询通信信令波束号集合")
    public CommonResult<List<Integer>> selectSpotBeamIdList(TimeQueryDTO queryDTO){
        return CommonResult.success(service.selectSpotBeamIdList(queryDTO));
    }

    @GetMapping("/selectImsiList")
    @ApiOperation(value = "查询IMSI分组集合")
    public CommonResult<List<String>> selectImsiList(TimeQueryDTO queryDTO){
        return CommonResult.success(service.selectImsiList(queryDTO));
    }

}

