package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.G3Fax;
import com.hssystem.service.bgan.G3FaxService;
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
@RequestMapping("/bgan/g3_fax")
@Api(tags = "1-4广播类型G3Fax(g3_fax)")
@ApiSort(4)
@Slf4j
public class G3FaxController {

    @Resource
    private G3FaxService g3FaxService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<G3Fax> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file, Integer code){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error("");
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error("");
        return CommonResult.success(g3FaxService.handleStrXml(ConvertUtils.multipartFileToString(file),code));
    }

}

