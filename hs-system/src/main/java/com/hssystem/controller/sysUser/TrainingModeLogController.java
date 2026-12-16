package com.hssystem.controller.sysUser;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.sysUser.TrainingModeLogQueryDTO;
import com.hssystem.dto.sysUser.TrainingModeLogSaveDTO;
import com.hssystem.model.sysUser.TrainingModeLog;
import com.hssystem.service.sysUser.TrainingModeLogService;
import com.hssystem.vo.sysUser.TrainingLogResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-10-22
 */
@RestController
@Api(tags = "训练模式日志")
@RequestMapping("/training-mode-log")
public class TrainingModeLogController {

    @Resource
    private TrainingModeLogService service;


    @GetMapping("/page")
    @ApiOperation(value = "分页查询训练模式日志")
    public CommonResult<IPage<TrainingModeLog>> page(TrainingModeLogQueryDTO queryDTO) {
        return CommonResult.success(service.page(queryDTO));
    }

    @GetMapping("/selectListByTrainingId")
    @ApiOperation(value = "根据训练ID查询训练日志")
    public CommonResult<List<TrainingModeLog>> selectListByTrainingId(@RequestParam("trainingId") String trainingId) {
        return CommonResult.success(service.selectListByTrainingId(trainingId));
    }


    @PostMapping("/save")
    @ApiOperation(value = "保存训练数据")
    @OperatorLogAnnotation(value = "保存训练数据")
    public CommonResult save(@RequestBody TrainingModeLogSaveDTO saveDTO) {
        service.save(saveDTO);
        return CommonResult.success();
    }

    @GetMapping("/selectResultByTrainingId")
    @ApiOperation(value = "查询训练模式评估结果")
    public CommonResult<TrainingLogResultVO> selectResultByTrainingId(TrainingModeLogQueryDTO queryDTO){
        return CommonResult.success(service.selectResultByTrainingId(queryDTO));
    }

}

