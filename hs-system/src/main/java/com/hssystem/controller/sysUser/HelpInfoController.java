package com.hssystem.controller.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.common.constant.Constants;
import com.hssystem.dto.sysUser.HelpInfoDTO;
import com.hssystem.model.sysUser.HelpInfo;
import com.hssystem.service.sysUser.HelpInfoService;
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
 * @since 2024-08-07
 */
@RestController
@RequestMapping("/help_info")
@Api(tags = "帮助")
@Slf4j
public class HelpInfoController {
    @Resource
    HelpInfoService helpInfoService;

    @GetMapping("getHelpInfoById")
    @ApiOperation(value = "通过ID查询帮助信息")
    @OperatorLogAnnotation(value = "通过ID查询帮助信息")
    public CommonResult<HelpInfo> getHelpInfoById(HelpInfoDTO helpInfoDTO) {
        try {
            if(helpInfoDTO == null || helpInfoDTO.getId() == null) {
                return CommonResult.error(Constants.OPERATOR_FAILED);
            }
            return CommonResult.success(helpInfoService.getHelpInfoById(helpInfoDTO.getId()), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("deleteHelpInfoById")
    @ApiOperation(value = "通过ID删除帮助信息")
    @OperatorLogAnnotation(value = "通过ID删除帮助信息")
    public CommonResult<Long> deleteHelpInfoById(@RequestBody HelpInfoDTO helpInfoDTO) {
        try {
            if(helpInfoDTO == null || helpInfoDTO.getId() == null
                    || !helpInfoService.deleteHelpInfoById(helpInfoDTO.getId())) {
                return CommonResult.error(Constants.OPERATOR_FAILED);
            }
            return CommonResult.success(helpInfoDTO.getId(), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("getHelpInfoListByKeyWord")
    @ApiOperation(value = "根据关键字查询帮助信息")
    @OperatorLogAnnotation(value = "根据关键字查询帮助信息")
    public CommonResult<IPage<HelpInfo>> getHelpInfoListByKeyWord(HelpInfoDTO helpInfoDTO) {
        try {
            return CommonResult.success(helpInfoService.getHelpInfoListByKeyWord(helpInfoDTO), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @GetMapping("getHelpInfoList")
    @ApiOperation(value = "查询帮助信息列表")
    public CommonResult<IPage<HelpInfo>> getHelpInfoList(HelpInfoDTO helpInfoDTO) {
        try {
            return CommonResult.success(helpInfoService.getHelpInfoList(helpInfoDTO), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("saveOrUpdateHelpInfo")
    @ApiOperation(value = "更新帮助信息")
    @OperatorLogAnnotation(value = "更新帮助信息")
    public CommonResult<Long> saveOrUpdateDeviceInfo(@RequestBody HelpInfo helpInfo) {
        try {
            return CommonResult.success(helpInfoService.saveOrUpdateHelpInfo(helpInfo), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }

    @PostMapping("exportPicture")
    @ApiOperation(value = "上传图片")
    @OperatorLogAnnotation(value = "上传图片")
    public CommonResult<String> exportPictureHelpInfo(@RequestParam(name = "file") MultipartFile file, Integer id) {
        try {
            return CommonResult.success(helpInfoService.exportPictureHelpInfo(file, id), Constants.OPERATOR_SUCCESS);
        } catch (Exception ex) {
            return CommonResult.error(Constants.OPERATOR_ERROR + ex.getMessage());
        }
    }
}

