package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.BearType;
import com.hssystem.service.bgan.BearTypeService;
import com.hssystem.vo.bgan.BearTypeVO;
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
@RequestMapping("/bgan/bear_type")
@Api(tags = "1-2载荷类型参照表(bear_type)")
@ApiSort(2)
@Slf4j
public class BearTypeController {

    @Resource
    BearTypeService service;

    @GetMapping("/getList")
    @ApiOperation(value = "获取载荷类型参照表")
    public CommonResult<List<BearTypeVO>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getBearName")
    @ApiOperation(value = "获取载荷类型")
    public CommonResult<String> getBearName(Integer bid){
        return CommonResult.success(service.getBearName(bid));
    }

    @GetMapping("/getScope")
    @ApiOperation(value = "获取适用范围")
    public CommonResult<String> getScope(Integer bid){
        return CommonResult.success(service.getScope(bid));
    }

}

