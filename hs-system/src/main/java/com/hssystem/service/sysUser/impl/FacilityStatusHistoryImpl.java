package com.hssystem.service.sysUser.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.mapper.sysUser.FacilityStatusHistoryMapper;
import com.hssystem.model.sysUser.FacilityStatusHistory;
import com.hssystem.service.sysUser.FacilityStatusHistoryService;
import org.springframework.stereotype.Service;

@Service
@DS(DataSourceConstants.SYS_USER)
public class FacilityStatusHistoryImpl extends ServiceImpl<FacilityStatusHistoryMapper, FacilityStatusHistory> implements FacilityStatusHistoryService {



}
