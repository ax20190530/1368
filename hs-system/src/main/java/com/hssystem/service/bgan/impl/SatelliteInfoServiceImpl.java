package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bgan.SatelliteInfoMapper;
import com.hssystem.model.bgan.SatelliteInfo;
import com.hssystem.service.bgan.SatelliteInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

import static com.hssystem.common.constant.RedisConstants.SATELLITE_INFO_LIST;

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
public class SatelliteInfoServiceImpl extends ServiceImpl<SatelliteInfoMapper, SatelliteInfo> implements SatelliteInfoService {

    @Resource
    SatelliteInfoMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<SatelliteInfo> getList() {
        List<SatelliteInfo> list = redisCache.getCacheList(SATELLITE_INFO_LIST);
        if (list.size() != 0)return list;
        LambdaQueryWrapper<SatelliteInfo> wrapper = new LambdaQueryWrapper<>();
        list = mapper.selectList(wrapper);
        redisCache.setCacheList(SATELLITE_INFO_LIST,list);
        return list;
    }

    @Override
    public String getName(Integer satelliteId) {
        List<SatelliteInfo> list = getList();
        if (list.size() == 0)return null;
        Optional<SatelliteInfo> result = list.stream().filter(p -> p.getSatelliteId().equals(satelliteId)).findFirst();
        return result.map(SatelliteInfo::getSatelliteName).orElse(null);
    }
}
