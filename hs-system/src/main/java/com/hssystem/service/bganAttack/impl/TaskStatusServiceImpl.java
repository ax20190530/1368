package com.hssystem.service.bganAttack.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bganAttack.TaskStatusMapper;
import com.hssystem.model.bganAttack.TaskStatus;
import com.hssystem.service.bganAttack.TaskStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.hssystem.common.constant.RedisConstants.TASK_STATUS_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-20
 */
@Service
@Slf4j
public class TaskStatusServiceImpl extends ServiceImpl<TaskStatusMapper, TaskStatus> implements TaskStatusService {

    @Resource
    TaskStatusMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<TaskStatus> getList() {
        List<TaskStatus> list = redisCache.getCacheList(TASK_STATUS_LIST);
        if (list.size() != 0)return list;
        LambdaQueryWrapper<TaskStatus> wrapper = new LambdaQueryWrapper<>();
        list = mapper.selectList(wrapper);
        redisCache.setCacheList(TASK_STATUS_LIST,list);
        return list;
    }

    @Override
    public String getStatus(Integer status) {
        List<TaskStatus> list = getList();
        if (list.size() == 0)return null;
        Optional<TaskStatus> result = list.stream().filter(p -> p.getStatus().equals(status)).findFirst();
        return result.map(TaskStatus::getLabel).orElse(null);
    }

}
