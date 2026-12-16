package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.DeviceLocationDTO;
import com.hssystem.model.bgan.DeviceLocation;
import com.hssystem.service.bgan.DeviceLocationService;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.validation.bgan.GetDeviceLocationGroup;
import com.hssystem.validation.bgan.SaveDeviceLocationGroup;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.repository.query.Param;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-01-26
 */
@RestController
@RequestMapping("/bgan/device_location")
@Api(tags = "1-3设备位置(device_location)")
@ApiSort(3)
@Slf4j
public class DeviceLocationController {

    @Resource
    private DeviceLocationService service;

    @GetMapping("/get")
    @ApiOperation(value = "获取设备位置")
    public CommonResult<DeviceLocation> get(){
        return CommonResult.success(service.get());
    }

    @GetMapping("/getList")
    @ApiOperation(value = "根据时间（单位：秒）获取设备位置列表")
    public CommonResult<List<DeviceLocation>> getList(@Validated(GetDeviceLocationGroup.class) DeviceLocationDTO deviceLocationDTO){
        return CommonResult.success(service.getList(deviceLocationDTO));
    }

    @PostMapping("/saveLocation")
    @ApiOperation(value = "手动设置自身位置")
    public void saveLocation(@Validated(SaveDeviceLocationGroup.class) @RequestBody DeviceLocationDTO dto){
        service.saveLocation(dto);
    }

}

