package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.mapper.bgan.BearTypeMapper;
import com.hssystem.model.bgan.BearType;
import com.hssystem.model.bgan.SatelliteInfo;
import com.hssystem.model.bganAttack.Task;
import com.hssystem.service.bgan.BearTypeService;
import com.hssystem.utils.StringUtils;
import com.hssystem.vo.bgan.BearTypeVO;
import com.hssystem.vo.bganAttack.TaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.hssystem.common.constant.RedisConstants.REDIS_BEAR_TYPE_LIST;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-05-16
 */
@Service
@Slf4j
public class BearTypeServiceImpl extends ServiceImpl<BearTypeMapper, BearType> implements BearTypeService {

    @Resource
    BearTypeMapper mapper;

    @Resource
    RedisCache redisCache;

    @Override
    public List<BearTypeVO> getList() {
        List<BearTypeVO> vos = redisCache.getCacheList(REDIS_BEAR_TYPE_LIST);
        if (vos.size() != 0)return vos;
        LambdaQueryWrapper<BearType> wrapper = new LambdaQueryWrapper<>();
        List<BearType> list = mapper.selectList(wrapper);
        vos = list.stream().map(this::convertVO).collect(Collectors.toList());
        redisCache.setCacheList(REDIS_BEAR_TYPE_LIST,vos);
        return vos;
    }

    @Override
    public String getBearName(Integer bid) {
        BearTypeVO bearType = getBearTypeByBid(bid);
        if (StringUtils.isNull(bearType))return null;
        return bearType.getBearName();
    }

    @Override
    public String getScope(Integer bid) {
        BearTypeVO bearType = getBearTypeByBid(bid);
        if (StringUtils.isNull(bearType))return null;
        return bearType.getScope();
    }

    @Override
    public Integer getBeamType(Integer bid) {
        BearTypeVO bearType = getBearTypeByBid(bid);
        if (StringUtils.isNull(bearType))return null;
        return bearType.getBeamType();
    }

    public BearTypeVO getBearTypeByBid(Integer bid){
        if (StringUtils.isNull(bid))return null;
        List<BearTypeVO> list = getList();
        if (list.size() == 0)return null;
        return list.stream().filter(p -> p.getBearId().equals(bid)).findFirst().orElse(null);
    }

    public BearTypeVO convertVO(BearType bearType){
        if (StringUtils.isNull(bearType))return null;
        BearTypeVO vo = new BearTypeVO();
        BeanUtils.copyProperties(bearType,vo);
        vo.setBeamType(vo.getBeamType());
        vo.setBeamLabel(vo.getBeamLabel());
        return vo;
    }
}
