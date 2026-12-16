package com.hssystem.controller.sysUser;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.dto.sysUser.OperatorLogDTO;
import com.hssystem.model.sysUser.OperatorLog;
import com.hssystem.service.sysUser.OperatorLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@RestController
@RequestMapping("/operator_log")
@Api(tags = "日志")
@Slf4j
public class OperatorLogController {
    @Resource
    private OperatorLogService operatorLogService;

    @PostMapping("query")
    @ApiOperation(value = "查询操作日志")
    public CommonResult<IPage<OperatorLog>> query(@RequestBody OperatorLogDTO operatorLogDTO) {
        try {
            return CommonResult.success(operatorLogService.getOperatorLog(operatorLogDTO), SysUserConstants.SUC_QUERY_LOG_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_QUERY_LOG_MSG + ex.getMessage());
        }
    }

    @PostMapping("/export")
    @ApiOperation(value = "导出操作日志")
    @OperatorLogAnnotation(value = "导出操作日志")
    public void exportLog(@RequestBody OperatorLogDTO operatorLogDTO, HttpServletRequest request, HttpServletResponse response){
        operatorLogService.exportLog(operatorLogDTO, request, response);
    }
}

