package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bgan.SignalTypeMapper;
import com.hssystem.model.bgan.SignalType;
import com.hssystem.service.bgan.SignalTypeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.hssystem.common.constant.RedisConstants.REDIS_SIGNAL_TYPE_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-04-08
 */
@Service
public class SignalTypeServiceImpl extends ServiceImpl<SignalTypeMapper, SignalType> implements SignalTypeService {

    @Resource
    SignalTypeMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<SignalType> getList() {
        List<SignalType> list = redisCache.getCacheList(REDIS_SIGNAL_TYPE_LIST);
        if (list.size() != 0)return list;
        LambdaQueryWrapper<SignalType> wrapper = new LambdaQueryWrapper<>();
        list = mapper.selectList(wrapper);
        redisCache.setCacheList(REDIS_SIGNAL_TYPE_LIST,list);
        return list;
    }

    @Override
    public String getSignalTypeById(Integer id) {
        List<SignalType> list = getList();
        Optional<SignalType> result = list.stream().filter(p -> p.getId().equals(id)).findFirst();
        return result.map(SignalType::getSignalName).orElse(null);
    }
}
