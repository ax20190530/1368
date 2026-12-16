package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.ResultHandler;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface SysLogMapper extends BaseMapper<SysLog> {

    void selectStreamResultHandler(ResultHandler<SysLog> resultHandler);

}
