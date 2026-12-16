package com.hssystem.service.bganAttack.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bganAttack.TaskTypeMapper;
import com.hssystem.model.bganAttack.TaskType;
import com.hssystem.service.bganAttack.TaskTypeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.hssystem.common.constant.RedisConstants.REDIS_TASK_TYPE_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@Service
@Slf4j
public class TaskTypeServiceImpl extends ServiceImpl<TaskTypeMapper, TaskType> implements TaskTypeService {

    @Resource
    TaskTypeMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<TaskType> getList() {
        List<TaskType> taskTypes = redisCache.getCacheList(REDIS_TASK_TYPE_LIST);
        if (taskTypes.size() != 0)return taskTypes;
        LambdaQueryWrapper<TaskType> wrapper = new LambdaQueryWrapper<>();
        taskTypes = mapper.selectList(wrapper);
        redisCache.setCacheList(REDIS_TASK_TYPE_LIST,taskTypes);
        return taskTypes;
    }

    @Override
    public String getTaskTypeByType(Integer type) {
        List<TaskType> list = getList();
        if (list.size() == 0)return null;
        Optional<TaskType> result = list.stream().filter(p -> p.getId().equals(type)).findFirst();
        return result.map(TaskType::getName).orElse(null);
    }
}
