package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.UdiIsdn;
import com.hssystem.service.bgan.UdiIsdnService;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
@RestController
@RequestMapping("/bgan/udi_isdn")
@Api(tags = "1-22广播类型UdiIsdn(udi_isdn)")
@ApiSort(22)
@Slf4j
public class UdiIsdnController {

    @Resource
    private UdiIsdnService udiIsdnService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<UdiIsdn> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file, Integer code){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error("");
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error("");
        return CommonResult.success(udiIsdnService.handleStrXml(ConvertUtils.multipartFileToString(file),code));
    }

}

