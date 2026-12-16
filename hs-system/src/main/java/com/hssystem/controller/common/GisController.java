package com.hssystem.controller.common;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.common.SpotBeamControlResult;
import com.hssystem.service.common.GisService;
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
 * @since 2024-02-03
 */
@RestController
@RequestMapping("/bgan/gis")
@Api(tags = "GIS操作")
@Slf4j
public class GisController {

    @Resource
    GisService gisService;

    @GetMapping("/createSTRtreeBySatelliteId")
    @ApiOperation(value = "根据卫星ID创建区域波束索引")
    public CommonResult<String> createSTRtreeBySatelliteId(Integer satelliteId){
        gisService.createSTRtreeBySatelliteId(satelliteId);
        return CommonResult.success();
    }

    @GetMapping("/lonLatInPolygon")
    @ApiOperation(value = "根据经纬度获取波束ID")
    public CommonResult<List<Integer>> lonLatInPolygon(Double lon, Double lat,Integer beamType){
        return CommonResult.success(gisService.lonLatInPolygon(lon,lat,beamType));
    }

    @GetMapping("/getSpotBeamControlResult")
    @ApiOperation(value = "根据经纬度获取2个区域,7个窄点波束")
    public CommonResult<SpotBeamControlResult> getSpotBeamControlResult(Double lon, Double lat){
        return CommonResult.success(gisService.getSpotBeamControlResult(lon,lat));
    }

}

