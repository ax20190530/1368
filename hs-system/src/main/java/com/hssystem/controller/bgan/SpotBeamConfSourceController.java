package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.SpotBeamConfSource;
import com.hssystem.service.bgan.SpotBeamConfSourceService;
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
 * @since 2024-07-18
 */
@RestController
@RequestMapping("/bgan/spot_beam_conf_source")
@Api(tags = "1-16波束控制服务来源参照表(spot_beam_conf_source)")
@ApiSort(16)
@Slf4j
public class SpotBeamConfSourceController {

    @Resource
    private SpotBeamConfSourceService service;

    @GetMapping("/getList")
    @ApiOperation(value = "查询所有波束控制服务来源")
    public CommonResult<List<SpotBeamConfSource>> getList(){
        return CommonResult.success(service.getList());
    }

    @GetMapping("/getSpotBeamConfSourceByType")
    @ApiOperation(value = "根据type获取波束控制服务来源")
    public CommonResult<SpotBeamConfSource> getSpotBeamConfSourceByType(Integer type){
        return CommonResult.success(service.getSpotBeamConfSourceByType(type));
    }

}

