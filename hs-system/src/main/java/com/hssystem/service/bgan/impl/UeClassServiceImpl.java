package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bgan.UeClassMapper;
import com.hssystem.model.bgan.UeClass;
import com.hssystem.service.bgan.UeClassService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

import static com.hssystem.common.constant.RedisConstants.REDIS_UE_CLASS_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-05-16
 */
@Service
public class UeClassServiceImpl extends ServiceImpl<UeClassMapper, UeClass> implements UeClassService {

    @Resource
    UeClassMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<UeClass> getList() {
        List<UeClass> ueClasses = redisCache.getCacheList(REDIS_UE_CLASS_LIST);
        if (ueClasses.size() != 0)return ueClasses;
        LambdaQueryWrapper<UeClass> wrapper = new LambdaQueryWrapper<>();
        ueClasses = mapper.selectList(wrapper);
        redisCache.setCacheList(REDIS_UE_CLASS_LIST,ueClasses);
        return ueClasses;
    }
}
