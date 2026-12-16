package com.hssystem.controller.sysUser;


import com.alibaba.fastjson.JSONObject;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.sysUser.DataManageDTO;
import com.hssystem.dto.sysUser.SysConfigSaveDTO;
import com.hssystem.dto.sysUser.WebTableConfigDTO;
import com.hssystem.model.sysUser.WebTableConfig;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.model.system.SysConfig;
import com.hssystem.service.sysUser.SysConfigService;
import com.hssystem.service.sysUser.WebTableConfigService;
import com.hssystem.utils.FastJsonUtil;
import com.hssystem.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-07-15
 */
@RestController
@RequestMapping("/config")
@Api(tags = "配置")
@Slf4j
public class SysConfigController {

    @Autowired
    private SysConfigService sysConfigService;
    @Resource
    private WebTableConfigService webTableConfigService;

    @PostMapping("/savaSysConfig")
    @ApiOperation(value = "保存功放设置")
    @OperatorLogAnnotation(value = "保存功放设置")
    public CommonResult savaSysConfig(@RequestBody SysConfigSaveDTO saveDTO){
        try {
            sysConfigService.savePowerAmplifierInfoList(saveDTO);
            return CommonResult.success();
        }catch (Exception e){
            return CommonResult.error("添加配置异常！");
        }
    }

    @PostMapping("/saveAntennaInfo")
    @ApiOperation(value = "保存天线设置")
    @OperatorLogAnnotation(value = "保存天线设置")
    public CommonResult saveAntennaInfo(@RequestBody SysConfigSaveDTO saveDTO){
        try {
            sysConfigService.saveAntennaInfo(saveDTO);
            return CommonResult.success();
        }catch (Exception e){
            return CommonResult.error("添加配置异常！");
        }
    }

    @GetMapping("/getSysConfig")
    @ApiOperation(value = "查询功放设置")
    public CommonResult<SysConfig> getSysConfig(@RequestParam("configKey") String configKey) {
        try {
            return CommonResult.success(sysConfigService.getConfigValue(configKey));
        } catch (Exception e) {
            return CommonResult.error("查询配置异常！");
        }
    }

    @PostMapping("/updateByKey")
    @ApiOperation(value = "更新配置")
    public CommonResult<String> updateByKey(@RequestBody SysConfigSaveDTO saveDTO) {
        try {
            sysConfigService.updateByKey(saveDTO.getConfigKey(),saveDTO.getConfigValue());
            return CommonResult.success("更新配置成功！");
        } catch (Exception e) {
            return CommonResult.error("更新配置异常！");
        }
    }

    @GetMapping("/getValue")
    @ApiOperation(value = "查询配置")
    public CommonResult<String> getValue(@RequestParam("configKey") String configKey) {
        try {
            String value = sysConfigService.getValue(configKey);
            return CommonResult.success(value,"查询配置成功！");
        } catch (Exception e) {
            return CommonResult.error("查询配置异常！");
        }
    }



    @GetMapping("/powerAmplifierInfoList")
    @ApiOperation(value = "查询功放设备状态")
    public CommonResult<List<SignalChainStatus>> powerAmplifierInfoList(){
        try {
            return CommonResult.success(sysConfigService.powerAmplifierInfoList());
        } catch (Exception e) {
            return CommonResult.error("查询配置异常！");
        }
    }

    @GetMapping("/getDataManageTimeConfig")
    @ApiOperation(value = "查询数据管理时间设置")
    public CommonResult<Object> getDataManageTimeConfig(){
        try {
            return CommonResult.success(sysConfigService.getDataManageTimeConfig());
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }

    @PostMapping("/setDataManageTimeConfig")
    @ApiOperation(value = "设置数据管理时间设置")
    @OperatorLogAnnotation(value = "设置数据管理时间设置")
    public CommonResult<Object> setDataManageTimeConfig(@Valid @RequestBody DataManageDTO dataManageDTO){
        try {
            sysConfigService.setDataManageTimeConfig(dataManageDTO);
            return CommonResult.success();
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }

    @GetMapping("/selectWebTableConfig")
    @ApiOperation(value = "查询前端表格配置")
    public CommonResult<WebTableConfig> selectWebTableConfig(WebTableConfigDTO queryDTO){
        try {
            return CommonResult.success(webTableConfigService.selectList(queryDTO));
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }

    @PostMapping("/saveWebTableConfig")
    @ApiOperation(value = "保存前端表格配置")
    @OperatorLogAnnotation(value = "保存前端表格配置")
    public CommonResult<List<WebTableConfig>> saveWebTableConfig(@RequestBody WebTableConfigDTO saveDTO){
        try {
            webTableConfigService.save(saveDTO);
            return CommonResult.success();
        } catch (Exception e) {
            return CommonResult.error("保存异常！");
        }
    }


    @GetMapping("/stopService")
    @ApiOperation(value = "停止服务")
    @OperatorLogAnnotation(value = "停止服务")
    public CommonResult<WebTableConfig> stopService(@RequestParam("serviceName") String serviceName){
        try {
            sysConfigService.stopService(serviceName);
            return CommonResult.success();
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }

    @GetMapping("/startService")
    @ApiOperation(value = "启动服务")
    @OperatorLogAnnotation(value = "启动服务")
    public CommonResult<WebTableConfig> startService(@RequestParam("serviceName") String serviceName,@RequestParam("serviceJar") String serviceJar){
        try {
            sysConfigService.startService(serviceName,serviceJar);
            return CommonResult.success();
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }


    @GetMapping("/restartService")
    @ApiOperation(value = "重启服务")
    @OperatorLogAnnotation(value = "重启服务")
    public CommonResult<WebTableConfig> restartService(@RequestParam("serviceName") String serviceName,@RequestParam("serviceJar") String serviceJar){
        try {
            sysConfigService.restartService(serviceName,serviceJar);
            return CommonResult.success();
        } catch (Exception e) {
            return CommonResult.error("查询异常！");
        }
    }





}

