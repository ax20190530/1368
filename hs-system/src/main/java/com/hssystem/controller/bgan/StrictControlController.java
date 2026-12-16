package com.hssystem.controller.bgan;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.StrictControlDTO;
import com.hssystem.model.bgan.StrictControl;
import com.hssystem.service.bgan.StrictControlService;
import com.hssystem.utils.TokenTool;
import com.hssystem.vo.sysUser.UserVO;
import com.mysql.cj.util.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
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
 * @since 2024-06-07
 */
@RestController
@RequestMapping("/bgan/strict_control")
@Api(tags = "1-19严控管理(strict_control)")
@ApiSort(19)
@Slf4j
public class StrictControlController {

    @Resource
    StrictControlService strictControlService;

    @PostMapping("/saveOrUpdateControl")
    @ApiOperation(value = "批量新增或批量编辑")
    public CommonResult<List<StrictControl>> saveOrUpdateControl(@RequestHeader("Authorization") String token,@RequestBody List<StrictControl> strictControls){
        if(StringUtils.isNullOrEmpty(token))return CommonResult.error("no token info");
        UserVO userVO = TokenTool.getUserToken(token,UserVO.class);
        if(userVO == null)return CommonResult.error("no");
        return CommonResult.success(strictControlService.saveOrUpdateControl(userVO,strictControls));
    }

    @PostMapping("/getControlPage")
    @ApiOperation(value = "分页模糊排序查询")
    public CommonResult<IPage<StrictControl>> getControlPage(@RequestBody StrictControlDTO strictControlDTO){
        return CommonResult.success(strictControlService.getControlPage(strictControlDTO));
    }

    @GetMapping("/exportControl")
    @ApiOperation(value = "导出")
    @OperatorLogAnnotation(value = "严控管理导出")
    public ResponseEntity<InputStreamResource> exportControl(){
        return strictControlService.exportControl();
    }

    @GetMapping("/verifyControl")
    @ApiOperation(value = "获取严控等级")
    public CommonResult<Integer> verifyControl(String imsi,String imei,String callerNumber,String calledNumber){
        return CommonResult.success(strictControlService.verifyControl(imsi,imei,callerNumber,calledNumber));
    }


    @PostMapping("/importControl")
    @ApiOperation(value = "导入")
    @OperatorLogAnnotation(value = "严控管理导入")
    public CommonResult<String> exportControl(@RequestParam(name = "file") MultipartFile file, @RequestHeader("Authorization") String token){
        if(StringUtils.isNullOrEmpty(token))return CommonResult.error("no token info");
        UserVO userVO = TokenTool.getUserToken(token,UserVO.class);
        if(userVO == null)return CommonResult.error("no");
        return CommonResult.success(strictControlService.importControl(file,userVO));
    }

}

