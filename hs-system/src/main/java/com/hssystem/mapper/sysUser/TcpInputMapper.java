package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.TcpInput;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-11-25
 */
@DS(DataSourceConstants.SYS_USER)
@Mapper
public interface TcpInputMapper extends BaseMapper<TcpInput> {

    String getDataByType(String beginDate);

}
