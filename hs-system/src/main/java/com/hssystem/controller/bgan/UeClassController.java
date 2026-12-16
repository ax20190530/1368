package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.UeClass;
import com.hssystem.service.bgan.UeClassService;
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
 * @since 2024-05-16
 */
@RestController
@RequestMapping("/bgan/ue_class")
@Api(tags = "1-23UeClass参照表(ue_class)")
@ApiSort(23)
@Slf4j
public class UeClassController {

    @Resource
    UeClassService service;

    @GetMapping("/getList")
    @ApiOperation(value = "获取UeClass参照表")
    public CommonResult<List<UeClass>> getList(){
        return CommonResult.success(service.getList());
    }

}

