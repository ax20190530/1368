package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hssystem.dto.sysUser.BackupTaskQueryDTO;
import com.hssystem.dto.sysUser.BackupTaskSaveDTO;
import com.hssystem.model.sysUser.BackupsTask;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.vo.SchemaTableInfoVO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-10-18
 */
public interface BackupsTaskService extends IService<BackupsTask> {


    List<SchemaTableInfoVO> selectTableInfo(String schemaName);

    IPage<BackupsTask> page(BackupTaskQueryDTO queryDTO);


    void exportDataTask(BackupTaskSaveDTO saveDTO);

    void callOffTask(Long id);

    void startBackupTask(Long id);

    String getBackupFileUrl();

    void download(Long id, HttpServletResponse response);
}
