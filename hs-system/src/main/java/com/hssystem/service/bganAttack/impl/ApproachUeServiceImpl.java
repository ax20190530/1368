package com.hssystem.service.bganAttack.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.mapper.bganAttack.ApproachUeMapper;
import com.hssystem.model.bganAttack.ApproachUe;
import com.hssystem.service.bganAttack.ApproachUeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 抵近任务时帧收到的用户信息 服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-23
 */
@Service
@Slf4j
public class ApproachUeServiceImpl extends ServiceImpl<ApproachUeMapper, ApproachUe> implements ApproachUeService {

    @Resource
    ApproachUeMapper mapper;

    @Override
    public ApproachUe addOrEdit(ApproachUe approachUe) {
        if (!saveOrUpdate(approachUe))return null;
        return approachUe;
    }

    @Override
    public ApproachUe handleApproachUe(JSONObject jo) {
        return null;
    }
}
