package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.SysFpgaChannelConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-08-30
 */
@DS(DataSourceConstants.SYS_USER)
public interface SysFpgaChannelConfigMapper extends BaseMapper<SysFpgaChannelConfig> {

    void setIsUseFalse();

    void setIsUseTrueById(@Param("id") Integer id);



}
