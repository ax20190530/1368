package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.dto.sysUser.BackupTaskQueryDTO;
import com.hssystem.dto.sysUser.BackupTaskSaveDTO;
import com.hssystem.model.sysUser.BackupsTask;
import com.hssystem.mapper.sysUser.BackupsTaskMapper;
import com.hssystem.scheduled.BackupTaskScheduled;
import com.hssystem.scheduled.ScheduledManage;
import com.hssystem.service.sysUser.BackupsTaskService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.utils.FileUtil;
import com.hssystem.utils.HttpResponseUtils;
import com.hssystem.vo.SchemaTableInfoVO;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-10-18
 */
@Service
public class BackupsTaskServiceImpl extends ServiceImpl<BackupsTaskMapper, BackupsTask> implements BackupsTaskService {


    @Value("${upload.backupTable}")
    public String backupTable;
    @Value("${upload.backupFileUrl}")
    public String backupFileUrl;
    @Resource(name = "scheduledExecutorService")
    private ScheduledExecutorService scheduledExecutorService;

    @Override
    public List<SchemaTableInfoVO> selectTableInfo(String schemaName) {
        List<String> tableList =  Arrays.asList(backupTable.split(","));
        return baseMapper.selectTable(schemaName,tableList);
    }

    @Override
    public IPage<BackupsTask> page(BackupTaskQueryDTO queryDTO) {
        LambdaQueryWrapper<BackupsTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(BackupsTask::getCreateTime);
        return baseMapper.selectPage(new Page<>(queryDTO.getPageNum(),queryDTO.getPageSize()),wrapper);
    }


    @Override
    public void exportDataTask(BackupTaskSaveDTO saveDTO) {
        // 新增
        saveDTO.setUrl(saveDTO.getUrl() + File.separator + DateFormatUtils.format(new Date(),"yyyyMMdd-HHmmss") + File.separator + saveDTO.getDatabaseName());
        BackupsTask backupsTask = new BackupsTask();
        BeanUtils.copyProperties(saveDTO,backupsTask);
        baseMapper.insert(backupsTask);

        this.addScheduled(backupsTask);
    }

    /**
     * 取消任务
     * @param id
     */
    public void callOffTask(Long id){

        ScheduledManage.cancelScheduled(RedisConstants.BACKUP_TASK_SCHEDULED + ":" + id);

        baseMapper.updateStatusById(id,3);
    }

    /**
     * 开启任务
     * @param id
     */
    public void startBackupTask(Long id){
        try {
            BackupsTask backupsTask = baseMapper.selectById(id);
            if (backupsTask.getStatus() != 3){
                return;
            }
            this.addScheduled(backupsTask);

            baseMapper.updateStatusById(id,1);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 添加定时任务,执行一次
     * @param backupsTask
     */
    private void addScheduled(BackupsTask backupsTask){
        try {
            // 创建线程开启数据库备份
            List<SchemaTableInfoVO> schemaTableInfoVOS = selectTableInfo(backupsTask.getDatabaseName());
            if (Objects.isNull(schemaTableInfoVOS)){
                throw new RuntimeException("未找到符合数据!");
            }
            ScheduledFuture<?> schedule = scheduledExecutorService.schedule(new BackupTaskScheduled(backupsTask,baseMapper,schemaTableInfoVOS), 0, TimeUnit.SECONDS);

            String key  = RedisConstants.BACKUP_TASK_SCHEDULED + ":" + backupsTask.getId();
            // 添加全局定时任务
            ScheduledManage.setScheduled(key, Collections.singletonList(schedule));
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public String getBackupFileUrl(){
        return backupFileUrl;
    }


    @Override
    public void download(Long id, HttpServletResponse response) {
        // 获取备份任务信息
        BackupsTask backupsTask = baseMapper.selectById(id);
        if (Objects.isNull(backupsTask)){
            throw new RuntimeException("未查询到当前任务信息！");
        }
        if (StringUtils.isEmpty(backupsTask.getUrl())){
            throw new RuntimeException("未查询到文件信息！");
        }
        String url = backupsTask.getUrl();
        String zipUrl = backupsTask.getUrl()  + "zip.zip";
        // 压缩路径
        FileUtil.toZip(url, zipUrl);
        // 返回Zip流
        HttpResponseUtils.backZipStream(response,"backTaskFile",zipUrl);
        // 删除压缩文件
//        FileUtil.clearFiles(zipUrl);
    }
}
