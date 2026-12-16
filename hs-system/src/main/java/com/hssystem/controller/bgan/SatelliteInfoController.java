package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.SatelliteInfo;
import com.hssystem.service.bgan.SatelliteInfoService;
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
 * @since 2024-07-18
 */
@RestController
@RequestMapping("/bgan/satellite_info")
@Api(tags = "1-10卫星信息(satellite_info)")
@ApiSort(10)
@Slf4j
public class SatelliteInfoController {

    @Resource
    private SatelliteInfoService service;

    @GetMapping("/getList")
    @ApiOperation(value = "查询所有卫星信息")
    public CommonResult<List<SatelliteInfo>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getName")
    @ApiOperation(value = "根据卫星ID获取卫星名称")
    public CommonResult<String> getName(Integer satelliteId){
        return CommonResult.success(service.getName(satelliteId));
    }

}

