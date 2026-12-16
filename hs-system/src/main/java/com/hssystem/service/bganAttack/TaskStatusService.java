package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bganAttack.TaskStatus;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-20
 */
public interface TaskStatusService extends IService<TaskStatus> {

    List<TaskStatus> getList();

    String getStatus(Integer status);

}
