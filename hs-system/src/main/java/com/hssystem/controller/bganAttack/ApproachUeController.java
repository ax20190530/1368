package com.hssystem.controller.bganAttack;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bganAttack.ApproachUe;
import com.hssystem.service.bganAttack.ApproachUeService;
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
 * 抵近任务时帧收到的用户信息 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
@RestController
@RequestMapping("/bgan_attack/approach_ue")
@Slf4j
@Api(tags = "抵近终端")
public class ApproachUeController {

    @Resource
    ApproachUeService service;

    @PostMapping("saveOrUpdate")
    @ApiOperation(value = "添加、编辑抵近终端")
    @OperatorLogAnnotation(value = "添加、编辑抵近终端")
    public CommonResult<ApproachUe> saveOrUpdate(@RequestBody ApproachUe approachUe){
        return CommonResult.success(service.addOrEdit(approachUe));
    }


}

