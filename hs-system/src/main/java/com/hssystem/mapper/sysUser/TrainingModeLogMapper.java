package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.TrainingModeLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-10-22
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface TrainingModeLogMapper extends BaseMapper<TrainingModeLog> {

}
