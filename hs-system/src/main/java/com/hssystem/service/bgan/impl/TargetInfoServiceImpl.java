package com.hssystem.service.bgan.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.TargetInfoDTO;
import com.hssystem.mapper.bgan.TargetInfoMapper;
import com.hssystem.model.bgan.TargetInfo;
import com.hssystem.service.bgan.TargetInfoService;
import com.hssystem.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.Date;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-06-14
 */
@Service
@Slf4j
public class TargetInfoServiceImpl extends ServiceImpl<TargetInfoMapper, TargetInfo> implements TargetInfoService {

    @Resource
    private TargetInfoMapper mapper;

    @Override
    public IPage<TargetInfo> getTargetInfoPage(TargetInfoDTO targetInfoDTO) {
        Page<TargetInfo> page = new Page<>(targetInfoDTO.getPageNum(), targetInfoDTO.getPageSize());
        LambdaQueryWrapper<TargetInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TargetInfo::getCreateTime);
        if (targetInfoDTO.getTargetName() != null & !targetInfoDTO.getTargetName().equals(""))
            wrapper.like(TargetInfo::getTargetName, targetInfoDTO.getTargetName());
        if (targetInfoDTO.getImsi() != null & !targetInfoDTO.getImsi().equals(""))
            wrapper.like(TargetInfo::getImsi, targetInfoDTO.getImsi());
        if (targetInfoDTO.getImei() != null & !targetInfoDTO.getImei().equals(""))
            wrapper.like(TargetInfo::getImei, targetInfoDTO.getImei());
        if (targetInfoDTO.getCallNumber() != null & !targetInfoDTO.getCallNumber().equals(""))
            wrapper.like(TargetInfo::getCallNumber, targetInfoDTO.getCallNumber());
        if (targetInfoDTO.getStartTime() != null && !targetInfoDTO.getStartTime().equals("") && targetInfoDTO.getEndTime() != null && !targetInfoDTO.getEndTime().equals("")) {
            wrapper.ge(TargetInfo::getCreateTime, targetInfoDTO.getStartTime());
            wrapper.le(TargetInfo::getCreateTime, targetInfoDTO.getEndTime());
        }
        return mapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional
    public void saveOrUpdateTarget(TargetInfo targetInfo) {
        saveOrUpdate(targetInfo);
    }

    @Override
    public TargetInfo getTargetInfo(TargetInfoDTO targetInfoDTO) {
        LambdaQueryWrapper<TargetInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TargetInfo::getUpdateTime);
//        if (targetInfoDTO.getImsi() != null & !targetInfoDTO.getImsi().equals(""))
//            wrapper.eq(TargetInfo::getImsi, targetInfoDTO.getImsi());
        if (targetInfoDTO.getUserId() != null & !targetInfoDTO.getUserId().equals(""))
            wrapper.eq(TargetInfo::getUserId, targetInfoDTO.getUserId());
        return mapper.selectOne(wrapper);
    }

    public TargetInfo mergeTargetInfo(TargetInfo oInfo, TargetInfo nInfo){
        try {
            for (Field field:TargetInfo.class.getDeclaredFields()) {
                field.setAccessible(true);
                Object oValue = field.get(oInfo);
                Object nValue = field.get(nInfo);
                if (nValue == null) field.set(nInfo,oValue);
            }
            return nInfo;
        }catch (Exception e){
            log.error("TargetInfoServiceImpl MergeTargetInfo Exception",e);
            return null;
        }
    }
}
