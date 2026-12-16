package com.hssystem.controller.sysUser;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.annotation.OperatorLogAnnotation;
import com.hssystem.common.base.CommonResult;
import com.hssystem.dto.sysUser.BackupTaskQueryDTO;
import com.hssystem.dto.sysUser.BackupTaskSaveDTO;
import com.hssystem.model.sysUser.BackupsTask;
import com.hssystem.service.sysUser.BackupsTaskService;
import com.hssystem.vo.SchemaTableInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xxxx
 * @since 2024-10-18
 */
@RestController
@RequestMapping("/backups-task")
@Api(tags = "数据备份管理")
public class BackupsTaskController {

    @Autowired
    private BackupsTaskService service;

    @GetMapping("/selectTableInfo")
    @ApiOperation(value = "根据数据库查询表以及含义")
    public CommonResult<List<SchemaTableInfoVO>> selectTableInfo(@RequestParam("schemaName") String schemaName){
        return CommonResult.success(service.selectTableInfo(schemaName));
    }

    @GetMapping("/page")
    @ApiOperation(value = "分页查询任务")
    public CommonResult<IPage<BackupsTask>> page(BackupTaskQueryDTO queryDTO){
        return CommonResult.success(service.page(queryDTO));

    }

    @PostMapping("/exportDataTask")
    @ApiOperation(value = "创建数据导出定时任务")
    @OperatorLogAnnotation(value = "创建数据导出定时任务")
    public CommonResult exportDataTask(@RequestBody BackupTaskSaveDTO saveDTO){
        service.exportDataTask(saveDTO);
        return CommonResult.success();
    }

    @GetMapping("/callOffBackupTask")
    @ApiOperation(value = "取消备份任务")
    @OperatorLogAnnotation(value = "取消备份任务")
    public CommonResult<List<SchemaTableInfoVO>> callOffTask(@RequestParam("id") Long id){
        try {
            service.callOffTask(id);
            return CommonResult.success();
        }catch (Exception e){
            e.printStackTrace();
            return CommonResult.error("取消任务失败！");
        }
    }

    @GetMapping("/startBackupTask")
    @ApiOperation(value = "开启任务")
    @OperatorLogAnnotation(value = "开启任务")
    public CommonResult<List<SchemaTableInfoVO>> startBackupTask(@RequestParam("id") Long id){
        try {
            service.startBackupTask(id);
            return CommonResult.success();
        }catch (Exception e){
            e.printStackTrace();
            return CommonResult.error("开启任务失败！");
        }
    }

    @GetMapping("/delById")
    @ApiOperation(value = "删除任务")
    @OperatorLogAnnotation(value = "删除任务")
    public CommonResult delById(@RequestParam("id") Integer id) {
        service.removeById(id);
        return CommonResult.success();
    }

    @GetMapping("/getBackupFileUrl")
    @ApiOperation(value = "查询备份文件保留路径")
    public CommonResult<String> getBackupFileUrl(){
        try {
            return CommonResult.success(service.getBackupFileUrl(),"查询成功！");
        }catch (Exception e){
            e.printStackTrace();
            return CommonResult.error("获取备份文件路径失败！");
        }
    }

    @ApiOperation(value = "下载文件")
    @GetMapping("/download")
    @OperatorLogAnnotation(value = "下载文件")
    public void download(@RequestParam("id") Long id, HttpServletResponse response){
        service.download(id,response);
    }
}

