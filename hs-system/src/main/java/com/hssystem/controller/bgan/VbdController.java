package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.Vbd;
import com.hssystem.service.bgan.VbdService;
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
@RequestMapping("/bgan/vbd")
@Api(tags = "1-25广播类型Vbd(vbd)")
@ApiSort(25)
@Slf4j
public class VbdController {

    @Resource
    private VbdService vbdService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<Vbd> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file, Integer code){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error("");
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error("");
        return CommonResult.success(vbdService.handleStrXml(ConvertUtils.multipartFileToString(file),code));
    }

}

