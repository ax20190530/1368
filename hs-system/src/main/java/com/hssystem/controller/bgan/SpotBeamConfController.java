package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.bgan.SpotBeamConf;
import com.hssystem.service.bgan.SpotBeamConfService;
import com.hssystem.vo.bgan.SpotBeamConfVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-03-02
 */
@RestController
@RequestMapping("/bgan/spot_beam_conf")
@Api(tags = "1-15波束控制服务(spot_beam_conf)")
@ApiSort(15)
@Slf4j
public class SpotBeamConfController {

    @Resource
    private SpotBeamConfService spotBeamConfService;

    @GetMapping("/getSpotBeamConf")
    @ApiOperation(value = "查询控制波束服务")
    public CommonResult<SpotBeamConfVO> getSpotBeamConf(){
        return CommonResult.success(spotBeamConfService.getSpotBeamConf());
    }

    @PostMapping("/saveOrUpdateSpotBeamConf")
    @ApiOperation(value = "新增或编辑控制波束服务")
    @OperatorLogAnnotation(value = "新增或编辑控制波束服务")
    public CommonResult<SpotBeamConfVO> saveOrUpdateSpotBeamConf(@RequestBody SpotBeamConf spotBeamConf){
        return CommonResult.success(spotBeamConfService.saveOrUpdateSpotBeamConf(spotBeamConf));
    }

}

