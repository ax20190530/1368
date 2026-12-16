package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.RegionalLbandFreqConstants;
import com.hssystem.dto.bgan.RegionalLbandFreqDTO;
import com.hssystem.model.bgan.RegionalLbandFreq;
import com.hssystem.service.bgan.RegionalLbandFreqService;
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
@RequestMapping("/bgan/regional_lband_freq")
@Api(tags = "1-7区域波束前向注册频率(regional_lband_freq)")
@ApiSort(7)
@Slf4j
public class RegionalLbandFreqController {

    @Resource
    private RegionalLbandFreqService regionalLbandFreqService;


    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<List<RegionalLbandFreq>> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error(RegionalLbandFreqConstants.ERR_NULL_LBAND_MSG);
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error(RegionalLbandFreqConstants.ERR_SUFFIX_LBAND_MSG);
        return CommonResult.success(regionalLbandFreqService.handleStrXml(ConvertUtils.multipartFileToString(file)));
    }


    @GetMapping("/getListBySid")
    @ApiOperation(value = "根据卫星ID获取前向频率数据")
    public CommonResult<List<RegionalLbandFreq>> getById(Integer sid){
        return CommonResult.success(regionalLbandFreqService.getListBySid(sid));
    }


}

