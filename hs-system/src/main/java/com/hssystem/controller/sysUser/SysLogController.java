package com.hssystem.controller.sysUser;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.SysUserConstants;
import com.hssystem.dto.sysUser.SysLogDTO;
import com.hssystem.model.sysUser.SysLog;
import com.hssystem.service.sysUser.SysLogService;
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
 * @since 2024-07-02
 */
@RestController
@RequestMapping("/sys_log")
@Api(tags = "日志")
@Slf4j
public class SysLogController {

    @Resource
    private SysLogService sysLogService;

    @PostMapping("query")
    @ApiOperation(value = "查询系统日志")
    public CommonResult<IPage<SysLog>> query(@RequestBody SysLogDTO SysLogDTO) {
        try {
            return CommonResult.success(sysLogService.getSysLog(SysLogDTO), SysUserConstants.SUC_QUERY_LOG_MSG);
        } catch (Exception ex) {
            return CommonResult.error(SysUserConstants.ERR_QUERY_LOG_MSG + ex.getMessage());
        }
    }
}

