package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.SpotBeamMapConstants;
import com.hssystem.dto.bgan.SpotBeamMapDTO;
import com.hssystem.model.bgan.SpotBeamMap;
import com.hssystem.service.bgan.SpotBeamMapService;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-01-22
 */
@RestController
@RequestMapping("/bgan/spot_beam_map")
@Api(tags = "1-18点波束映射图(spot_beam_map)")
@ApiSort(18)
@Slf4j
public class SpotBeamMapController {
    @Resource
    private SpotBeamMapService spotBeamMapService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<List<SpotBeamMap>> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error(SpotBeamMapConstants.ERR_NULL_MAP_MSG);
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error(SpotBeamMapConstants.ERR_SUFFIX_MAP_MSG);
        return CommonResult.success(spotBeamMapService.handleStrXml(ConvertUtils.multipartFileToString(file)));
    }

    @GetMapping("/getSpotBeamMapByType")
    @ApiOperation(value = "根据类型获取点波束地图数据")
    public CommonResult<List<SpotBeamMap>> getSpotBeamMapByType(SpotBeamMapDTO spotBeamMapDTO){
        return CommonResult.success(spotBeamMapService.getSpotBeamMapByType(spotBeamMapDTO));
    }

    @PostMapping("/getAllSpotBeamMapByList")
    @ApiOperation(value = "根据宽点波束列表获取所有窄点波束地图数据")
    public CommonResult<List<SpotBeamMap>> getAllSpotBeamMap(@RequestBody SpotBeamMapDTO spotBeamMapDTO){
        return CommonResult.success(spotBeamMapService.getAllSpotBeamMap(spotBeamMapDTO));
    }
}

