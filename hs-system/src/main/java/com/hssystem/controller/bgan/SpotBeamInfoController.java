package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.SpotBeamInfoDTO;
import com.hssystem.model.bgan.SpotBeamInfo;
import com.hssystem.service.bgan.SpotBeamInfoService;
import com.hssystem.vo.bgan.NarrowFreqInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-05-15
 */
@RestController
@RequestMapping("/bgan/spot_beam_info")
@Api(tags = "1-17波束信息(spot_beam_info)")
@ApiSort(17)
@Slf4j
public class SpotBeamInfoController {

    @Resource
    SpotBeamInfoService service;

    @GetMapping("/getSpotBeamInfoBySatelliteId")
    @ApiOperation(value = "根据卫星ID获取点波束地图数据")
    public CommonResult<List<SpotBeamInfo>> getSpotBeamInfoBySatelliteId(SpotBeamInfoDTO dto){
        return CommonResult.success(service.getSpotBeamInfoBySatelliteId(dto));
    }


    @GetMapping("/getNarrowFreqInfoMap")
    @ApiOperation(value = "获取窄点波束前、反向频点信息")
    public CommonResult<Map<Integer, NarrowFreqInfoVO>> getNarrowFreqInfoMap(){
        return CommonResult.success(service.getNarrowFreqInfoMap());
    }

}

