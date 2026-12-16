package com.hssystem.common.minio.controller;

import com.hssystem.common.base.CommonResult;
import com.hssystem.common.minio.dto.MinioDTO;
import com.hssystem.common.minio.service.MinioService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/minio")
@Api(tags = "minio操作")
@Slf4j
public class MinioController {

    @Resource
    private MinioService service;

    @PostMapping("/getFile")
    @ApiOperation(value = "获取文件流")
    public CommonResult<String> getFile(String bucket,String filePath){
        return CommonResult.success(service.getFile(bucket,filePath));
    }

    @PostMapping("/upload")
    @ApiOperation(value = "上传文件")
    public CommonResult<String> upload(@RequestParam(name = "file") MultipartFile file,String filePath){
        return CommonResult.success(service.upload(file,filePath));
    }

    @GetMapping("/delete")
    @ApiOperation(value = "删除文件")
    public CommonResult<String> delete(@RequestParam("fileUrl") String fileUrl){
        if (service.delete(fileUrl))return CommonResult.success();
        else return CommonResult.error();
    }

//    @GetMapping("/obtain")
//    @ApiOperation(value = "查看文件是否存在")
//    public CommonResult<String> obtain(String filePath,String fileName){
//        return CommonResult.success(service.delete(filePath,fileName));
//    }

    @GetMapping("/download")
    @ApiOperation(value = "下载文件")
    public CommonResult<String> download(HttpServletResponse res, MinioDTO dto){
        service.download(res,dto);
        return CommonResult.success();
    }


    @GetMapping("/downloadFile")
    @ApiOperation(value = "下载文件（cs）")
    public CommonResult download(String fileUrl){
        service.downloadFile(fileUrl);
        return CommonResult.success();
    }

}
