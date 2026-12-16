package com.hssystem.controller.bganAttack;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bganAttack.PageTaskDTO;
import com.hssystem.dto.bganAttack.SaveOrEditTaskDTO;
import com.hssystem.dto.bganAttack.TaskDTO;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.model.bganAttack.TaskScheduledFuture;
import com.hssystem.service.bganAttack.TaskService;
import com.hssystem.utils.TokenTool;
import com.hssystem.vo.bganAttack.TaskStatisticalInfoVO;
import com.hssystem.vo.bganAttack.TaskStatusVO;
import com.hssystem.vo.bganAttack.TaskVO;
import com.hssystem.vo.sysUser.UserVO;
import com.mysql.cj.util.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@RestController
@RequestMapping("/bgan_attack/task")
@Api(tags = "任务列表")
@Slf4j
public class TaskController {

    @Resource
    private TaskService service;

    @PostMapping("saveOrEditTask")
    @ApiOperation(value = "新增/编辑任务")
    @OperatorLogAnnotation(value = "新增/编辑任务")
    public CommonResult<TaskVO> saveOrEditTask(@RequestHeader("Authorization") String token, @Valid @RequestBody SaveOrEditTaskDTO dto){
        if(StringUtils.isNullOrEmpty(token))return CommonResult.error("no token info");
        UserVO userVO = TokenTool.getUserToken(token,UserVO.class);
        if(userVO == null)return CommonResult.error("no");
        return CommonResult.success(service.saveOrEditTask(userVO,dto));
    }

    @PostMapping("executeTask")
    @ApiOperation(value = "执行任务")
    @OperatorLogAnnotation(value = "执行任务")
    public CommonResult<TaskVO> executeTask(@RequestBody SaveOrEditTaskDTO dto){
        return CommonResult.success(service.executeTask(dto));
    }

    @GetMapping("sendStatusById")
    @ApiOperation(value = "任务状态发送哨位软件")
    public CommonResult sendStatusById(@RequestParam("taskId") String taskId, @RequestParam("status") Integer status) {
        service.changeStatus(taskId, status);
        return CommonResult.success();
    }

    @PostMapping("cancelTask")
    @ApiOperation(value = "取消任务")
    @OperatorLogAnnotation(value = "取消任务")
    public CommonResult<TaskVO> cancelTask(@RequestBody SaveOrEditTaskDTO dto){
        return CommonResult.success(service.cancelTask(dto));
    }

    @GetMapping("getAllScheduledFuture")
    @ApiOperation(value = "获取行动计时器列表")
    public CommonResult<List<TaskScheduledFuture>> cancelTask(){
        return CommonResult.success(service.getAllScheduledFuture());
    }

    @PostMapping("restTask")
    @ApiOperation(value = "行动复位")
    @OperatorLogAnnotation(value = "行动复位")
    public CommonResult<TaskVO> restTask(@RequestBody SaveOrEditTaskDTO dto){
        return CommonResult.success(service.restTask(dto));
    }

    @PostMapping("suspendTask")
    @ApiOperation(value = "执行完成")
    @OperatorLogAnnotation(value = "执行完成")
    public CommonResult<TaskVO> suspendTask(@RequestBody SaveOrEditTaskDTO dto){
        return CommonResult.success(service.suspendTask(dto));
    }

    @PostMapping("deleteTask")
    @ApiOperation(value = "删除任务")
    @OperatorLogAnnotation(value = "删除任务")
    public CommonResult<TaskVO> deleteTask(@RequestBody SaveOrEditTaskDTO dto){
        return CommonResult.success(service.deleteTask(dto));
    }

    @PostMapping("copyTask")
    @ApiOperation(value = "复制任务")
    @OperatorLogAnnotation(value = "复制任务")
    public CommonResult<TaskVO> copyTask(@RequestHeader("Authorization") String token,@RequestBody SaveOrEditTaskDTO dto){
        if(StringUtils.isNullOrEmpty(token))return CommonResult.error("no token info");
        UserVO userVO = TokenTool.getUserToken(token,UserVO.class);
        if(userVO == null)return CommonResult.error("no");
        return CommonResult.success(service.copyTask(userVO,dto));
    }


    @PostMapping("pageList")
    @ApiOperation(value = "分页查询任务")
    public CommonResult<IPage<TaskVO>> pageList(@RequestBody PageTaskDTO dto){
        return CommonResult.success(service.pageList(dto));
    }

    @GetMapping("getVoByTaskId")
    @ApiOperation(value = "根据taskId获取任务详情")
    public CommonResult<TaskVO> getVoByTaskId(String taskId){
        return CommonResult.success(service.getVoByTaskId(taskId));
    }

    @PostMapping("getListByTaskIds")
    @ApiOperation(value = "根据taskIds获取任务详情列表")
    public CommonResult<List<TaskVO>> getVoListByTaskIds(@RequestBody TaskDTO dto){
        return CommonResult.success(service.getVoListByTaskIds(dto.getTaskIds()));
    }


    @GetMapping("getTaskStatisticalInfo")
    @ApiOperation(value = "根据taskId获取统计信息")
    public CommonResult<TaskStatisticalInfoVO> getTaskStatisticalInfo(String taskId){
        return CommonResult.success(service.getTaskStatisticalInfo(taskId));
    }

    @GetMapping("getTaskStatusList")
    @ApiOperation(value = "获取行动执行状态")
    public CommonResult<List<TaskStatusVO>> getTaskStatusList(@RequestParam("checkRec") Boolean checkRec){
        return CommonResult.success(service.getTaskStatusList(checkRec));
    }

    @GetMapping("exportEvaluateReport")
    @ApiOperation(value = "导出评估报告")
    @OperatorLogAnnotation(value = "导出评估报告")
    public void exportEvaluateReport(@RequestParam("taskId") String taskId, HttpServletResponse response){
        service.exportEvaluateReport(taskId,response);
    }

}

