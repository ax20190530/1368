package com.hssystem.service.bganAttack.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bganAttack.FecDataHistoryMapper;
import com.hssystem.model.bganAttack.FecDataHistory;
import com.hssystem.service.bganAttack.FecDataHistoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-30
 */
@Service
public class FecDataHistoryServiceImpl extends ServiceImpl<FecDataHistoryMapper, FecDataHistory> implements FecDataHistoryService {

    @Resource
    FecDataHistoryMapper mapper;

    @Override
    public List<FecDataHistory> getFileListByBearType(Integer bearTypeId) {
        LambdaQueryWrapper<FecDataHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FecDataHistory::getBearTypeId, bearTypeId);
        queryWrapper.orderByDesc(FecDataHistory::getCreateTime);
        queryWrapper.last("limit 10");
        return mapper.selectList(queryWrapper);
    }

    @Override
    public boolean saveFecDataHistory(FecDataHistory fecDataHistory) {
        return mapper.insert(fecDataHistory) > 0;
    }

    @Override
    public boolean deleteFecDataById(Integer fecDataId) {
        return mapper.deleteById(fecDataId) > 0;
    }

}
