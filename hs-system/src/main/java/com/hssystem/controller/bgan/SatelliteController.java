package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.SatelliteConstants;
import com.hssystem.dto.bgan.LocationDTO;
import com.hssystem.service.bgan.SatelliteService;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.vo.bgan.SatelliteVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;


/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-01-19
 */
@RestController
@RequestMapping("/bgan/satellite")
@Api(tags = "1-9卫星位置(satellite)")
@ApiSort(9)
@Slf4j
public class SatelliteController {

    @Resource
    private SatelliteService satelliteService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<List<SatelliteVO>> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error(SatelliteConstants.ERR_NULL_SATELLITE_MSG);
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error(SatelliteConstants.ERR_SUFFIX_SATELLITE_MSG);
        return CommonResult.success(satelliteService.handleStrXml(ConvertUtils.multipartFileToString(file)));
    }

    @GetMapping("/getSatelliteList")
    @ApiOperation(value = "查询各个卫星位置的列表")
    public CommonResult<List<SatelliteVO>> getSatelliteList(){
        return CommonResult.success(satelliteService.getListVO());
    }

    @GetMapping("/getListByLocation")
    @ApiOperation(value = "根据位置查询各个卫星位置的列表")
    public CommonResult<List<SatelliteVO>> getListByLocation(LocationDTO dto){
        return CommonResult.success(satelliteService.getListByLocation(dto));
    }

}

