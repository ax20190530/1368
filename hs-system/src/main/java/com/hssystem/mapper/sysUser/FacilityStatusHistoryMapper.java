package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.FacilityStatusHistory;
import com.hssystem.model.sysUser.HelpInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-08-07
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface FacilityStatusHistoryMapper extends BaseMapper<FacilityStatusHistory> {



}
