package com.hssystem.controller.sysUser;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.sysUser.SafetyParamConfigExportDTO;
import com.hssystem.dto.sysUser.SafetyParamConfigQueryDTO;
import com.hssystem.model.sysUser.SafetyParamConfig;
import com.hssystem.service.sysUser.SafetyParamConfigService;
import com.hssystem.vo.sysUser.ImsiStatusVO;
import com.hssystem.vo.sysUser.SafetyParamConfigVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-10-16
 */
@RestController
@RequestMapping("/safety-param-config")
@Api(tags = "安全参数管理")
@Slf4j
public class SafetyParamConfigController {

    @Resource
    private SafetyParamConfigService service;

    @GetMapping("/selectList")
    @ApiOperation(value = "查询集合")
    public CommonResult<List<SafetyParamConfig>> selectList(SafetyParamConfigQueryDTO queryDTO) {
        try {
            return CommonResult.success(service.selectList(queryDTO));
        } catch (Exception e) {
            return CommonResult.error("查询配置异常！");
        }
    }

    @GetMapping("/selectImsiAndDetails")
    @ApiOperation(value = "查询密钥信息")
    public CommonResult<List<SafetyParamConfigVO>> selectImsiAndDetails() {
        try {
            return CommonResult.success(service.selectImsiAndDetails());
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }


    @GetMapping("/page")
    @ApiOperation(value = "分页查询")
    public CommonResult<IPage<SafetyParamConfig>> page(SafetyParamConfigQueryDTO queryDTO) {
        try {
            return CommonResult.success(service.page(queryDTO));
        } catch (Exception e) {
            return CommonResult.error("查询分页配置异常！");
        }
    }

    @PostMapping("/saveEncryptedFile")
    @ApiOperation(value = "AES数据加密保存")
    public CommonResult<String> saveEncryptedFile(@Validated @ModelAttribute SafetyParamConfigExportDTO dto) {
        service.saveEncryptedFile(dto);
        return CommonResult.success();
    }

    @PostMapping("/exportExcel")
    @ApiOperation(value = "导入数据")
    @OperatorLogAnnotation(value = "导入数据密钥信息")
    public CommonResult<String> exportExcel(@Validated @ModelAttribute SafetyParamConfigExportDTO dto, @RequestHeader("Authorization") String token) {
        service.exportExcel(dto,token);
        return CommonResult.success();
    }

    @GetMapping("del")
    @ApiOperation(value = "删除数据")
    @OperatorLogAnnotation(value = "删除数据密钥信息")
    public void delFPGAChannelConfigById(@RequestParam("id") Integer id) {
        try {
            service.del(id);
        } catch (Exception e) {
            log.error("删除数据失败！{}", e.getMessage());
            e.printStackTrace();
        }
    }


    @GetMapping("downloadTemplate")
    @ApiOperation(value = "下载导入模板")
    @OperatorLogAnnotation(value = "下载导入模板")
    public void downloadTemplate(HttpServletResponse response) {
        try {
            service.downloadTemplate(response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("selectUserStatus")
    @ApiOperation(value = "查询用户在线状态")
    public CommonResult<List<ImsiStatusVO>> selectUserStatus(){
        try {
            return CommonResult.success(service.selectUserStatus());
        } catch (Exception e) {
            log.error(e.getMessage());
            return CommonResult.error("查询失败！");
        }
    }

    @PostMapping("edit")
    @ApiOperation(value = "编辑安全参数")
    @OperatorLogAnnotation(value = "编辑安全参数")
    public CommonResult edit(@RequestBody SafetyParamConfig item){
        service.saveOrUpdate(item);
        return CommonResult.success();
    }



}