package com.hssystem.service.bgan.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.hssystem.common.constant.RedisConstants;
import com.hssystem.common.redis.RedisCache;
import com.hssystem.model.bgan.BDeviceInfo;
import com.hssystem.mapper.bgan.BDeviceInfoMapper;
import com.hssystem.model.bgan.SimCardInfo;
import com.hssystem.service.bgan.BDeviceInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.vo.bgan.ImeiBUserVO;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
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
public class BDeviceInfoServiceImpl extends ServiceImpl<BDeviceInfoMapper, BDeviceInfo> implements BDeviceInfoService {

    @Resource
    private RedisCache redisCache;

    /**
     * 查询IMSI数据
     * @return
     */
    public List<String> selectDeviceGroupDevice(){
        return baseMapper.selectDeviceGroupDevice();
    }


    public void updateBUserId(Long bUserId,List<String> imeiList){
        // 移除数据
        removeBUserId(bUserId);
        // 重新绑定
        for (String imei : imeiList) {
            LambdaQueryWrapper<BDeviceInfo> qWrapper = new LambdaQueryWrapper<>();
            qWrapper.eq(BDeviceInfo::getImei,imei);
            BDeviceInfo info = this.getOne(qWrapper);
            if (Objects.isNull(info)){
                BDeviceInfo nInfo = new BDeviceInfo();
                nInfo.setImei(imei);
                this.save(nInfo);
            }
        }
        LambdaUpdateWrapper<BDeviceInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(BDeviceInfo::getImei,imeiList);
        wrapper.set(BDeviceInfo::getBUserId,bUserId);
        this.update(wrapper);
    }

    @Override
    public void removeBUserId(Long bUserId){
        LambdaUpdateWrapper<BDeviceInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(BDeviceInfo::getBUserId,bUserId)
                .set(BDeviceInfo::getBUserId,null);
        this.update(wrapper);
    }

    @Override
    public List<Integer> bUserIdListByImeiList(List<String> imeiList){
        return baseMapper.bUserIdListByImeiList(imeiList);
    }

    @PostConstruct
    public void init() {
        setRedis();
    }

    public void setRedis(){
        redisCache.deleteObject(RedisConstants.IMEI_USER_INFO);

        List<ImeiBUserVO> imeiBUserVOS = this.baseMapper.selectImeiAndBUser();

        if (Objects.isNull(imeiBUserVOS) || imeiBUserVOS.size() == 0) {
            return;
        }
        redisCache.setCacheList(RedisConstants.IMEI_USER_INFO, imeiBUserVOS);
    }

}
