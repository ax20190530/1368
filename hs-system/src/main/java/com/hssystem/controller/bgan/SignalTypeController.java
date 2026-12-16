package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.SignalType;
import com.hssystem.service.bgan.SignalTypeService;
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
 * @since 2024-04-08
 */
@RestController
@RequestMapping("/bgan/signal_type")
@Api(tags = "1-12信令名称(signal_type)")
@ApiSort(12)
@Slf4j
public class SignalTypeController {

    @Resource
    private SignalTypeService service;

    @GetMapping("/getList")
    @ApiOperation(value = "查询所有信令参照表")
    public CommonResult<List<SignalType>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getSignalTypeById")
    @ApiOperation(value = "根据ID获取信令")
    public CommonResult<SignalType> getSignalTypeById(Integer id){
        return CommonResult.success(service.getSignalTypeById(id));
    }

}

