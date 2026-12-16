package com.hssystem.controller.bgan;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.bgan.SignalDataQueryDTO;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.service.bgan.SignalDataService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.CheckUtils;
import com.hssystem.utils.ConvertUtils;
import com.hssystem.vo.bgan.SpotBeamUserCountVO;
import com.hssystem.vo.bgan.TargetLocalVO;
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
 * @since 2024-02-03
 */
@RestController
@RequestMapping("/bgan/signal_data")
@Api(tags = "1-11信号数据(signal_data)")
@ApiSort(11)
@Slf4j
public class SignalDataController {

    @Resource
    private SignalDataService signalDataService;

    @PostMapping("/upload_xml")
    @ApiOperation(value = "xml导入")
    public CommonResult<SignalData> handleStrXml(@RequestPart @RequestParam(name = "file") MultipartFile file){
        if (CheckUtils.checkMultipartFile(file))return CommonResult.error("");
        if (CheckUtils.checkSuffix(file.getOriginalFilename()))return CommonResult.error("");
        return CommonResult.success(signalDataService.handleStrXml(ConvertUtils.multipartFileToString(file)));
    }

    @PostMapping("/getSignalPage")
    @ApiOperation(value = "分页模糊排序查询")
    public CommonResult<IPage<SignalData>> getSignalPage(@RequestBody SignalDataQueryDTO queryDTO){
        return CommonResult.success(signalDataService.getSignalPage(queryDTO));
    }

    @GetMapping("/selectSpotBeamIdList")
    @ApiOperation(value = "查询信令波束号集合")
    public CommonResult<List<Integer>> selectSpotBeamIdList(TimeQueryDTO queryDTO){
        return CommonResult.success(signalDataService.selectSpotBeamIdList(queryDTO));
    }

    @GetMapping("/selectImsiList")
    @ApiOperation(value = "查询IMSI分组集合")
    public CommonResult<List<String>> selectImsiList(TimeQueryDTO queryDTO){
        return CommonResult.success(signalDataService.selectImsiList(queryDTO));
    }

    @GetMapping("/getSignalList")
    @ApiOperation(value = "获取Redis内的信令数据（5min）")
    public CommonResult<List<SignalData>> getSignalList(){
        return CommonResult.success(signalDataService.getSignalList());
    }

    @GetMapping("/getSignalByImsi")
    @ApiOperation(value = "根据IMSI获取Redis内的信令数据（5min）")
    public CommonResult<List<SignalData>> getSignalByImsi(@RequestParam("imsi") String imsi){
        return CommonResult.success(signalDataService.getSignalByImsi(imsi));
    }

    @GetMapping("/getTargetList")
    @ApiOperation(value = "获取Redis内的目标信令数据（30min）")
    public CommonResult<List<SignalData>> getTargetList(){
        return CommonResult.success(signalDataService.getTargetList());
    }

    @GetMapping("/selectTargetLocalList")
    @ApiOperation(value = "获取Redis内的目标点位")
    public CommonResult<List<TargetLocalVO>> selectTargetLocalList() {
        List<SignalData> targetList = signalDataService.getTargetList();
        return CommonResult.success(BeanUtils.copBeanList(targetList, TargetLocalVO.class));
    }

    @GetMapping("/getTargetInfoByUserId")
    @ApiOperation(value = "根据用户ID查询用户目标信令")
    public CommonResult<SignalData> getTargetInfoByUserId(@RequestParam("userId") String userId) {
        return CommonResult.success(signalDataService.getTargetInfoByUserId(userId));
    }

    @GetMapping("/getTargetByImsi")
    @ApiOperation(value = "根据IMSI获取Redis内的目标信令数据（30min）")
    public CommonResult<List<SignalData>> getTargetByImsi(@RequestParam("imsi") String imsi){
        return CommonResult.success(signalDataService.getTargetByImsi(imsi));
    }

    @GetMapping("/getSpotBeamUserCount")
    @ApiOperation(value = "获取波束用户数量")
    public CommonResult<List<SpotBeamUserCountVO>> getSpotBeamUserCount(){
        return CommonResult.success(signalDataService.getSpotBeamUserCount());
    }
}

