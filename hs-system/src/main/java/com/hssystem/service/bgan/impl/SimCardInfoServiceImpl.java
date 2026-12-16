package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.model.bgan.SimCardInfo;
import com.hssystem.mapper.bgan.SimCardInfoMapper;
import com.hssystem.service.bgan.SimCardInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.vo.bgan.ImsiBUserVO;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
@Service
public class SimCardInfoServiceImpl extends ServiceImpl<SimCardInfoMapper, SimCardInfo> implements SimCardInfoService {

    @Resource
    private RedisCache redisCache;

    /**
     * 查询IMSI数据
     * @return
     */
    public List<String> selectImsiGroupImsi(){
        return baseMapper.selectImsiGroupImsi();
    }

    @Override
    public void updateBUserId(Long bUserId, List<String> imsiList) {
        // 移除数据
        removeBUserId(bUserId);
        // 重新绑定
        for (String imsi : imsiList) {
            LambdaQueryWrapper<SimCardInfo> qWrapper = new LambdaQueryWrapper<>();
            qWrapper.eq(SimCardInfo::getImsi,imsi);
            SimCardInfo info = this.getOne(qWrapper);
            if (Objects.isNull(info)){
                SimCardInfo nInfo = new SimCardInfo();
                nInfo.setImsi(imsi);
                this.save(nInfo);
            }
        }
        LambdaUpdateWrapper<SimCardInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(SimCardInfo::getImsi,imsiList);
        wrapper.set(SimCardInfo::getBUserId,bUserId);
        this.update(wrapper);
    }

    public void removeBUserId(Long bUserId){
        LambdaUpdateWrapper<SimCardInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SimCardInfo::getBUserId,bUserId)
                .set(SimCardInfo::getBUserId,null);
        this.update(wrapper);
    }

    @PostConstruct
    public void init() {
        this.setRedis();
    }

    @Override
    public void setRedis() {
        redisCache.deleteObject(RedisConstants.IMSI_USER_INFO);

        List<ImsiBUserVO> imsiBUserVOS = this.baseMapper.selectImsiAndBUser();

        if (Objects.isNull(imsiBUserVOS) || imsiBUserVOS.size() == 0) {
            return;
        }
        redisCache.setCacheList(RedisConstants.IMSI_USER_INFO, imsiBUserVOS);
    }

    @Override
    public List<Integer> bUserIdListByImsiList(List<String> imsiList) {
        return baseMapper.bUserIdListByImsiList(imsiList);
    }

}
