package com.hssystem.controller.common;


import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.model.common.BatchControlChannel;
import com.hssystem.model.system.RedisInfo;
import com.hssystem.service.common.CommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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
@RequestMapping("/bgan/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Resource
    CommonService commonService;

    @GetMapping("/getTime")
    @ApiOperation(value = "获取服务器时间戳")
    public CommonResult<Long> getTime(){
        return CommonResult.success(commonService.getTime());
    }

    @GetMapping("/removeRedis")
    @ApiOperation(value = "根据key删除Redis")
    public CommonResult<String> removeRedis(String key){
        commonService.removeRedis(key);
        return CommonResult.success();
    }

    @GetMapping("/getRedisInfo")
    @ApiOperation(value = "获取Redis内的信息")
    public CommonResult<RedisInfo> getRedisInfo(){
        return CommonResult.success(commonService.getRedisInfo());
    }

    @GetMapping("/clearAllRedisData")
    @ApiOperation(value = "清除所有的Redis")
    public CommonResult<String> clearAllRedisData(){
        return CommonResult.success(commonService.clearAllRedisData());
    }

    @PostMapping("batchChannel")
    @ApiOperation(value = "批量控制通道")
    public CommonResult<String> batchCommandControlChannel(@RequestBody List<BatchControlChannel> channels){
        commonService.batchCommandControlChannel(channels);
        return CommonResult.success();
    }
}

