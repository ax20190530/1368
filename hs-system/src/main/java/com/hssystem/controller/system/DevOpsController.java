package com.hssystem.controller.system;

import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.Constants;
import com.hssystem.common.kafka.model.BearTypeDataSendInfo;
import com.hssystem.common.kafka.model.FPGADataSaveInfo;
import com.hssystem.dto.system.DataCollectDTO;
import com.hssystem.model.bganAttack.FecDataHistory;
import com.hssystem.model.sysUser.SysFpgaChannelConfig;
import com.hssystem.service.bganAttack.FecDataHistoryService;
import com.hssystem.service.sysUser.SysFpgaChannelConfigService;
import com.hssystem.service.system.DevOpsService;
import com.hssystem.vo.system.BasicConfigVO;
import com.hssystem.vo.system.FPGAProcessInfoVO;
import com.hssystem.vo.system.SendDataByBearTypeStatusVO;
import com.hssystem.vo.system.StationConfigVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.List;


@RestController
@RequestMapping("/devOps")
@Api(tags = "运维运控")
@Slf4j
public class DevOpsController {

    @Resource
    private DevOpsService devOpsService;
    @Resource
    private FecDataHistoryService fecDataHistoryService;
    @Resource
    private SysFpgaChannelConfigService fpgaChannelConfigService;

    @PostMapping("startCollectData")
    @ApiOperation(value = "开始采集数据")
    @OperatorLogAnnotation(value = "开始采集数据")
    public CommonResult<String> startCollectData(@RequestBody DataCollectDTO dataCollectDTO) {
        try {
            if (devOpsService.startCollectData(dataCollectDTO)) {
                return CommonResult.success(Constants.OPERATOR_SUCCESS);
            } else {
                return CommonResult.success(Constants.OPERATOR_FAILED);
            }
        } catch (
                Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("stopCollectData")
    @ApiOperation(value = "停止采集数据")
    @OperatorLogAnnotation(value = "停止采集数据")
    public CommonResult<String> stopCollectData() {
        try {
            if (devOpsService.stopCollectData()) {
                return CommonResult.success(Constants.OPERATOR_SUCCESS);
            } else {
                return CommonResult.success(Constants.OPERATOR_FAILED);
            }
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("getCollectDataStatus")
    @ApiOperation(value = "获取采集数据状态")
    @OperatorLogAnnotation(value = "获取采集数据状态")
    public CommonResult<FPGADataSaveInfo> getCollectDataStatus() {
        try {
            return CommonResult.success(devOpsService.getCollectDataStatus(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("uploadFileForBearType")
    @ApiOperation(value = "上传FEC数据文件")
    @OperatorLogAnnotation(value = "上传FEC数据文件")
    public CommonResult<FecDataHistory> uploadFileForBearType(@RequestParam(name = "file") MultipartFile file, Integer bearTypeId) {
        try {
            FecDataHistory fecDataHistory = devOpsService.uploadFileForBearType(file, bearTypeId);
            if (fecDataHistory != null) {
                fecDataHistoryService.saveFecDataHistory(fecDataHistory);
                return CommonResult.success(fecDataHistory, Constants.OPERATOR_SUCCESS);
            }
            return CommonResult.error(Constants.OPERATOR_FAILED);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("deleteBearTypeFileById")
    @ApiOperation(value = "删除FEC数据文件")
    @OperatorLogAnnotation(value = "删除FEC数据文件")
    public CommonResult<Integer> deleteBearTypeFileById(@RequestBody BearTypeDataSendInfo bearTypeDataSendInfo) {
        try {
            if(bearTypeDataSendInfo.getFECDataId() == null || bearTypeDataSendInfo.getFECDataId().intValue() <= 0
            || !fecDataHistoryService.deleteFecDataById(bearTypeDataSendInfo.getFECDataId())){
                return CommonResult.error(Constants.OPERATOR_FAILED);
            }
            return CommonResult.success(bearTypeDataSendInfo.getFECDataId(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("getFileListByBearType")
    @ApiOperation(value = "根据载荷类型查询已上传的FEC数据")
    public CommonResult<List<FecDataHistory>> getFileListByBearType(@RequestBody BearTypeDataSendInfo bearTypeDataSendInfo) {
        try {
            if(bearTypeDataSendInfo != null && bearTypeDataSendInfo.getBearType() != null){
                List<FecDataHistory> fecDataHistoryList = fecDataHistoryService.getFileListByBearType(bearTypeDataSendInfo.getBearType());
                return CommonResult.success(fecDataHistoryList, Constants.OPERATOR_SUCCESS);
            }
            return CommonResult.error(Constants.OPERATOR_FAILED);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("startSendDataByBearType")
    @ApiOperation(value = "发射数据测试")
    @OperatorLogAnnotation(value = "发射数据测试")
    public CommonResult<String> startSendDataByBearType(@RequestBody BearTypeDataSendInfo bearTypeDataSendInfo) {
        try {
            log.info("startSendDataByBearType");
            if (devOpsService.startSendDataByBearType(bearTypeDataSendInfo)) {
                return CommonResult.success(Constants.OPERATOR_SUCCESS);
            } else {
                return CommonResult.success(Constants.OPERATOR_FAILED);
            }
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("stopSendDataByBearType")
    @ApiOperation(value = "停止发射")
    @OperatorLogAnnotation(value = "停止发射")
    public CommonResult<String> stopSendDataByBearType() {
        try {
            log.info("stopSendDataByBearType");
            if (devOpsService.stopSendDataByBearType()) {
                return CommonResult.success(Constants.OPERATOR_SUCCESS);
            } else {
                return CommonResult.success(Constants.OPERATOR_FAILED);
            }
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("getSendDataByBearTypeStatus")
    @ApiOperation(value = "获取发射状态")
    public CommonResult<SendDataByBearTypeStatusVO> getSendDataByBearTypeStatus() {
        try {
            return CommonResult.success(devOpsService.getSendDataByBearTypeStatus(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("clearSendDataByBearTypeLog")
    @ApiOperation(value = "清空发送数据日志")
    @OperatorLogAnnotation(value = "清空发送数据日志")
    public CommonResult<String> clearSendDataByBearTypeLog() {
        try {
            devOpsService.clearSendDataByBearTypeLog();
            return CommonResult.success(Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }


    @PostMapping("uploadFPGAZipFile")
    @ApiOperation(value = "上传FPGA载荷文件")
    @OperatorLogAnnotation(value = "上传FPGA载荷文件")
    public CommonResult<FPGAProcessInfoVO> uploadFPGAZipFile(@RequestParam(name = "file") MultipartFile file) {
        try {
            FPGAProcessInfoVO fpgaProcessInfoVO = devOpsService.uploadBitFileAndPrase(file);
            try {
                // 存储配置
                fpgaChannelConfigService.saveByFpgaProcessInfo(fpgaProcessInfoVO);
            } catch (Exception e) {
                return CommonResult.error("保存配置失败！请检查文件配置名称是否存在！");
            }
            return CommonResult.success(fpgaProcessInfoVO, Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("saveIsUseByTure")
    @ApiOperation(value = "修改上传的FPGA载荷文件为启用")
    @OperatorLogAnnotation(value = "修改上传的FPGA载荷文件为启用")
    public void saveIsUseByTure(@RequestParam("id") Integer id) {
        try {
            fpgaChannelConfigService.saveIsUseByTure(id);
        } catch (Exception e) {
            log.error("设置启用失败！请重新上传，{}", e);
            e.printStackTrace();
        }
    }

    @GetMapping("delFPGAChannelConfig")
    @ApiOperation(value = "删除上传的FPGA载荷文件配置")
    @OperatorLogAnnotation(value = "删除上传的FPGA载荷文件配置")
    public void delFPGAChannelConfigById(@RequestParam("id") Integer id) {
        try {
            fpgaChannelConfigService.delFPGAChannelConfigById(id);
        } catch (Exception e) {
            log.error("删除上传的FPGA载荷文件配置失败！{}", e);
            e.printStackTrace();
        }
    }

    @GetMapping("selectFPGAProcessInfoVOList")
    @ApiOperation(value = "查询上传FPGA载荷文件历史记录")
    public CommonResult<List<SysFpgaChannelConfig>> selectFPGAProcessInfoVOList() {
        try {
            return CommonResult.success(fpgaChannelConfigService.selectList());
        } catch (Exception e) {
            log.error("查询失败！{}", e.getMessage());
            return CommonResult.error("查询失败！");
        }
    }

    @PostMapping("loadFPGAProcess")
    @ApiOperation(value = "载入FPGA载荷")
    @OperatorLogAnnotation(value = "载入FPGA载荷")
    public CommonResult<String> loadFPGAProcess(@RequestBody FPGAProcessInfoVO fpgaProcessInfoVO) {
        try {
            //向7045发送socket指令
            fpgaChannelConfigService.loadFPGAProcess(fpgaProcessInfoVO);
            return CommonResult.success(Constants.OPERATOR_SUCCESS);
        } catch (Exception e) {
            return CommonResult.error(Constants.OPERATOR_ERROR + e.getMessage());
        }
    }

    @GetMapping("getFPGAProcess")
    @ApiOperation(value = "获取FPGA载荷通道信息")
    public CommonResult<FPGAProcessInfoVO> getFPGAProcess() {
        try {
            return CommonResult.success(devOpsService.getFPGAProcessConfigInfo(), Constants.OPERATOR_SUCCESS);
        }
        catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("getFPGATemplate")
    @ApiOperation(value = "获取FPGA载荷通道说明模板文件")
    public ResponseEntity<InputStreamResource> getFPGATemplate() {
        try {
            InputStreamResource resourceOut = new InputStreamResource(getClass().getResourceAsStream("/static/FPGATemplate.xml"));
            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=FPGATemplate.xml");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(resourceOut.contentLength())
                    .body(resourceOut);
        } catch (IOException e) {
            log.error("download FPGA template file exception", e);
            throw new RuntimeException(e);
        }
    }

    @GetMapping("getBasicConfig")
    @ApiOperation(value = "获取当前基本配置信息")
    public CommonResult<BasicConfigVO> getBasicConfig() {
        try {
            return CommonResult.success(devOpsService.getBasicConfig(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("updateBasicConfig")
    @ApiOperation(value = "修改基本配置信息")
    @OperatorLogAnnotation(value = "修改基本配置信息")
    public CommonResult<String> updateBasicConfig(@RequestBody BasicConfigVO basicConfig) {
        try {
            if(devOpsService.updateBasicConfig(basicConfig)) {
                return CommonResult.success(Constants.OPERATOR_SUCCESS);
            }
            return CommonResult.success(Constants.OPERATOR_FAILED);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("updateStationConfig")
    @ApiOperation(value = "修改功率配置信息")
    @OperatorLogAnnotation(value = "修改功率配置信息")
    public CommonResult<String> updateStationConfig(@RequestBody StationConfigVO stationConfigVO) {
        try {
            if(devOpsService.updateStationConfig(stationConfigVO)) {
                return CommonResult.success(Constants.OPERATOR_SUCCESS);
            }
            return CommonResult.success(Constants.OPERATOR_FAILED);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("getTrainingMode")
    @ApiOperation(value = "查询是否训练模式")
    public CommonResult<String> getTrainingMode() {
        return CommonResult.success(devOpsService.getTrainingMode(), "查询成功!");
    }

    @GetMapping("setTrainingMode")
    @ApiOperation(value = "设置训练模式")
    @OperatorLogAnnotation(value = "设置训练模式")
    public CommonResult setTrainingMode(String trainingMode) {
        devOpsService.setTrainingMode(trainingMode);
        return CommonResult.success();
    }

    @GetMapping("getSpotBeamControlMode")
    @ApiOperation(value = "查询波束控制模式")
    public CommonResult<String> getSpotBeamControlMode() {
        return CommonResult.success(devOpsService.getSpotBeamControlMode(), "查询成功!");
    }

    @GetMapping("setSpotBeamControlMode")
    @ApiOperation(value = "设置波束控制模式")
    @OperatorLogAnnotation(value = "设置训练模式")
    public CommonResult setSpotBeamControlMode(String spotBeamControlMode) {
        devOpsService.setSpotBeamControlMode(spotBeamControlMode);
        return CommonResult.success();
    }

}