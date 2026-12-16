package com.hssystem.controller.bgan;


import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.TargetPositionDTO;
import com.hssystem.dto.bgan.TargetPositionQueryDTO;
import com.hssystem.model.bgan.TargetPosition;
import com.hssystem.service.bgan.TargetPositionService;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.vo.bgan.PositionVO;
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
 * @since 2024-01-29
 */
@RestController
@RequestMapping("/bgan/user_position")
@Api(tags = "1-21目标位置(user_position)")
@ApiSort(21)
@Slf4j
public class TargetPositionController {

    @Resource
    private TargetPositionService targetPositionService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<TargetPosition> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error("");
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error("");
        return CommonResult.success(targetPositionService.handleStrXml(ConvertUtils.multipartFileToString(file)));
    }

    @GetMapping("/getPositionList")
    @ApiOperation(value = "根据时间（单位：秒）获取列表")
    public CommonResult<List<PositionVO>> getPositionList(TargetPositionDTO targetPositionDTO){
        return CommonResult.success(targetPositionService.getPositionList(targetPositionDTO));
    }

    @PostMapping("/getPositionListByImsis")
    @ApiOperation(value = "根据IMSI查询目标轨迹")
    public CommonResult<List<TargetPosition>> getPositionListByImsis(@RequestBody TargetPositionQueryDTO queryDTO){
        return CommonResult.success(targetPositionService.getPositionListByImsis(queryDTO));
    }

}

