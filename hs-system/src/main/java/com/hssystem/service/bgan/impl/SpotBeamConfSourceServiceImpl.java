package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bgan.SpotBeamConfSourceMapper;
import com.hssystem.model.bgan.SpotBeamConfSource;
import com.hssystem.service.bgan.SpotBeamConfSourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.hssystem.common.constant.RedisConstants.SPOT_BEAM_CONF_SOURCE_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-18
 */
@Service
@Slf4j
public class SpotBeamConfSourceServiceImpl extends ServiceImpl<SpotBeamConfSourceMapper, SpotBeamConfSource> implements SpotBeamConfSourceService {

    @Resource
    SpotBeamConfSourceMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<SpotBeamConfSource> getList() {
        List<SpotBeamConfSource> list = redisCache.getCacheList(SPOT_BEAM_CONF_SOURCE_LIST);
        if (list.size() != 0)return list;
        LambdaQueryWrapper<SpotBeamConfSource> wrapper = new LambdaQueryWrapper<>();
        list = mapper.selectList(wrapper);
        redisCache.setCacheList(SPOT_BEAM_CONF_SOURCE_LIST,list);
        return list;
    }

    @Override
    public SpotBeamConfSource getSpotBeamConfSourceByType(Integer type) {
        List<SpotBeamConfSource> list = getList();
        if (list.size() == 0)return null;
        Optional<SpotBeamConfSource> optional = list.stream().filter(p -> p.getType().equals(type)).findFirst();
        return optional.orElse(null);
    }

}
