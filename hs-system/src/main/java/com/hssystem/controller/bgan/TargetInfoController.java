package com.hssystem.controller.bgan;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.TargetInfoDTO;
import com.hssystem.model.bgan.TargetInfo;
import com.hssystem.service.bgan.TargetInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-06-14
 */
@RestController
@RequestMapping("/bgan/target_info")
@Api(tags = "1-20目标信息(target_info)")
@ApiSort(20)
@Slf4j
public class TargetInfoController {

    @Resource
    TargetInfoService targetInfoService;

    @PostMapping("/getTargetInfoPage")
    @ApiOperation(value = "分页模糊排序查询")
    @OperatorLogAnnotation(value = "目标信息分页模糊排序查询")
    public CommonResult<IPage<TargetInfo>> getTargetInfoPage(@RequestBody TargetInfoDTO targetInfoDTO){
        return CommonResult.success(targetInfoService.getTargetInfoPage(targetInfoDTO));
    }

    @PostMapping("/saveOrUpdateTarget")
    @ApiOperation(value = "新增/编辑目标信息")
    @OperatorLogAnnotation(value = "新增/编辑目标信息")
    public void saveOrUpdateTarget(@RequestBody TargetInfo targetInfo){
        targetInfoService.saveOrUpdateTarget(targetInfo);
    }

}

