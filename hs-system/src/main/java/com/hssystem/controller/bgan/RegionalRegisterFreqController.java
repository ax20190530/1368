package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.RegionalRegisterFreqConstants;
import com.hssystem.dto.bgan.RegionalRegisterFreqDTO;
import com.hssystem.model.bgan.RegionalRegisterFreq;
import com.hssystem.service.bgan.RegionalRegisterFreqService;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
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
 * @since 2024-02-04
 */
@RestController
@RequestMapping("/bgan/regional_register_freq")
@Api(tags = "1-8区域波束反向注册频率(regional_register_freq)")
@ApiSort(8)
@Slf4j
public class RegionalRegisterFreqController {

    @Resource
    private RegionalRegisterFreqService regionalRegisterFreqService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<List<RegionalRegisterFreq>> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error(RegionalRegisterFreqConstants.ERR_NULL_REGISTER_MSG);
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error(RegionalRegisterFreqConstants.ERR_SUFFIX_REGISTER_MSG);
        return CommonResult.success(regionalRegisterFreqService.handleStrXml(ConvertUtils.multipartFileToString(file)));
    }

//    @GetMapping("/getBySid")
//    @ApiOperation(value = "根据宽点波束获取反向频率数据")
//    public CommonResult<RegionalRegisterFreq> getBySid(Integer sid){
//        return CommonResult.success(regionalRegisterFreqService.getBySid(sid));
//    }
//
//    @PostMapping("/getListBySids")
//    @ApiOperation(value = "根据宽点波束列表获取所有反向频率数据")
//    public CommonResult<List<RegionalRegisterFreq>> getListBySids(@RequestBody RegionalRegisterFreqDTO regionalRegisterFreqDTO){
//        return CommonResult.success(regionalRegisterFreqService.getListBySids(regionalRegisterFreqDTO));
//    }

}

