package com.hssystem.service.bganAttack.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bganAttack.AttackRunnerStatusMapper;
import com.hssystem.model.bganAttack.AttackRunnerStatus;
import com.hssystem.service.bganAttack.AttackRunnerStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.hssystem.common.constant.RedisConstants.ATTACK_RUNNER_STATUS_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-19
 */
@Service
@Slf4j
public class AttackRunnerStatusServiceImpl extends ServiceImpl<AttackRunnerStatusMapper, AttackRunnerStatus> implements AttackRunnerStatusService {

    @Resource
    AttackRunnerStatusMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<AttackRunnerStatus> getList() {
        List<AttackRunnerStatus> list = redisCache.getCacheList(ATTACK_RUNNER_STATUS_LIST);
        if (list.size() != 0)return list;
        LambdaQueryWrapper<AttackRunnerStatus> wrapper = new LambdaQueryWrapper<>();
        list = mapper.selectList(wrapper);
        redisCache.setCacheList(ATTACK_RUNNER_STATUS_LIST,list);
        return list;
    }

    @Override
    public String getByStatus(Integer status) {
        List<AttackRunnerStatus> list = getList();
        if (list.size() == 0)return null;
        Optional<AttackRunnerStatus> result = list.stream().filter(p -> p.getStatus().equals(status)).findFirst();
        return result.map(AttackRunnerStatus::getLabel).orElse(null);
    }
}
