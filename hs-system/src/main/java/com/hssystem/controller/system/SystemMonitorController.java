package com.hssystem.controller.system;

import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.Constants;
import com.hssystem.common.kafka.model.ADDAInfo;
import com.hssystem.common.kafka.model.ChipInfo;
import com.hssystem.common.kafka.model.MachineInfo;
import com.hssystem.common.kafka.model.ServiceInfo;
import com.hssystem.model.system.FleetAntennaStatus;
import com.hssystem.model.system.SignalChainStatus;
import com.hssystem.service.system.SystemMonitorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/monitor")
@Api(tags = "系统监控")
@Slf4j
public class SystemMonitorController {

    @Resource
    private SystemMonitorService systemMonitorService;

    @PostMapping("getSignalChainStatus")
    @ApiOperation(value = "获取信号链路状态")
    public CommonResult<List<SignalChainStatus>> getSignalChainStatus() {
        try {
            return CommonResult.success(systemMonitorService.getSignalChainStatus(), Constants.OPERATOR_SUCCESS);
        } catch (
                Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("getADDAInfo")
    @ApiOperation(value = "获取ADDA信息")
    public CommonResult<ADDAInfo> getADDAInfo() {
        try {
            return CommonResult.success(systemMonitorService.getAddaInfo(), Constants.OPERATOR_SUCCESS);
        } catch (
                Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("getFleetAntennaStatus")
    @ApiOperation(value = "获取天线状态")
    public CommonResult<List<FleetAntennaStatus>> getFleetAntennaStatus() {
        try {
            return CommonResult.success(systemMonitorService.getFleetAntennaStatus(), Constants.OPERATOR_SUCCESS);
        } catch (
                Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("getChipStatus")
    @ApiOperation(value = "获取芯片状态")
    public CommonResult<List<ChipInfo>> getChipStatus() {
        try {
            return CommonResult.success(systemMonitorService.getChipStatus(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("getDeviceStatus")
    @ApiOperation(value = "获取设备状态")
    public CommonResult<Map<String, MachineInfo>> getDeviceStatus(){
        try {
            return CommonResult.success(systemMonitorService.getMachineInfoMap(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("getServiceStatus")
    @ApiOperation(value = "获取服务状态")
    public CommonResult<Map<String, ServiceInfo>> getServiceStatus() {
        try {
            return CommonResult.success(systemMonitorService.getServiceStatus(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("startService")
    @ApiOperation(value = "启动服务")
    @OperatorLogAnnotation(value = "启动服务")
    public CommonResult<ServiceInfo> startService(@RequestBody ServiceInfo serviceInfo) {
        try {
            systemMonitorService.startService(serviceInfo);
            return CommonResult.success(Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("stopService")
    @ApiOperation(value = "停止服务")
    @OperatorLogAnnotation(value = "停止服务")
    public CommonResult<ServiceInfo> stopService(@RequestBody ServiceInfo serviceInfo) {
        try {
            systemMonitorService.stopService(serviceInfo);
            return CommonResult.success(Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("restartService")
    @ApiOperation(value = "重启服务")
    @OperatorLogAnnotation(value = "重启服务")
    public CommonResult<ServiceInfo> restartService(@RequestBody ServiceInfo serviceInfo) {
        try {
            systemMonitorService.restartService(serviceInfo);
            return CommonResult.success(Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }
}
