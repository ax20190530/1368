package com.hssystem.service.bganAttack;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bganAttack.TaskType;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
public interface TaskTypeService extends IService<TaskType> {

    List<TaskType> getList();

    String getTaskTypeByType(Integer type);

}
