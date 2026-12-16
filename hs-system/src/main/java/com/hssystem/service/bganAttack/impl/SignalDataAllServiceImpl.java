package com.hssystem.service.bganAttack.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.dto.bganAttack.SignalDataAllQueryDTO;
import com.hssystem.model.bgan.SignalData;
import com.hssystem.model.bganAttack.SignalDataAll;
import com.hssystem.mapper.bganAttack.SignalDataAllMapper;
import com.hssystem.service.bganAttack.SignalDataAllService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * VIEW 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-01
 */
@Service
@DS(DataSourceConstants.BGAN_ATTACK)
public class SignalDataAllServiceImpl extends ServiceImpl<SignalDataAllMapper, SignalDataAll> implements SignalDataAllService {

    /**
     * 统一查询条件
     *
     * @param queryDTO
     * @return
     */
    private LambdaQueryWrapper<SignalDataAll> getQueryWrapper(SignalDataAllQueryDTO queryDTO) {
        LambdaQueryWrapper<SignalDataAll> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getTaskId()), SignalDataAll::getTaskId, queryDTO.getTaskId());
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getImsi()), SignalDataAll::getImsi, queryDTO.getImsi());
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getImei()), SignalDataAll::getImei, queryDTO.getImei());
        wrapper.like(StringUtils.isNotEmpty(queryDTO.getUserId()), SignalDataAll::getUserId, queryDTO.getUserId());

        // 查询号码
        if (!StringUtils.isEmpty(queryDTO.getCalledNumber()) || !StringUtils.isEmpty(queryDTO.getCallerNumber())) {
            wrapper.and(w -> w.like(SignalDataAll::getCalledNumber, queryDTO.getCalledNumber()).or()
                    .like(SignalDataAll::getCallerNumber, queryDTO.getCallerNumber()));
        }
        // 查询tbcnid
        if (Objects.nonNull(queryDTO.getTbcnidList()) && queryDTO.getTbcnidList().size() > 0) {
            wrapper.and(w -> w.in(SignalDataAll::getSignalTbcnid, queryDTO.getTbcnidList()).or()
                    .in(SignalDataAll::getUserTbcnid, queryDTO.getTbcnidList()));
        }

        wrapper.like(StringUtils.isNotEmpty(queryDTO.getPdpAddress()), SignalDataAll::getPdpAddress, queryDTO.getPdpAddress());
        wrapper.gt(StringUtils.isNotEmpty(queryDTO.getStartTime()), SignalDataAll::getStartTime, queryDTO.getStartTime());
        wrapper.lt(StringUtils.isNotEmpty(queryDTO.getEndTime()), SignalDataAll::getStartTime, queryDTO.getEndTime());
        wrapper.in(Objects.nonNull(queryDTO.getSignalDirection()) && queryDTO.getSignalDirection().size() > 0, SignalDataAll::getSignalDirection, queryDTO.getSignalDirection());
        wrapper.orderByDesc(SignalDataAll::getStartTime);

        // Ptmsi集合查询
        wrapper.in(Objects.nonNull(queryDTO.getPtmsiList()) && queryDTO.getPtmsiList().size() > 0,
                SignalDataAll::getPtmsi, queryDTO.getPtmsiList());
        // 波束号集合查询
        wrapper.in(Objects.nonNull(queryDTO.getSpotBeamIdList()) && queryDTO.getSpotBeamIdList().size() > 0,
                SignalDataAll::getSpotBeamId, queryDTO.getSpotBeamIdList());
        return wrapper;
    }


    @Override
    public IPage<SignalDataAll> page(SignalDataAllQueryDTO queryDTO) {
        LambdaQueryWrapper<SignalDataAll> queryWrapper = this.getQueryWrapper(queryDTO);
        return this.page(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), queryWrapper);
    }

    /**
     * 查询IMSI分组集合
     *
     * @param queryDTO
     * @return
     */
    public List<String> selectImsiList(TimeQueryDTO queryDTO) {
        return baseMapper.selectImsiList(queryDTO);
    }

    /**
     * 查询波束号分组集合
     *
     * @param queryDTO
     * @return
     */
    public List<Integer> selectSpotBeamIdList(TimeQueryDTO queryDTO) {
        return baseMapper.selectSpotBeamIdList(queryDTO)
                .stream()
                .sorted()
                .collect(Collectors.toList());
    }

}
