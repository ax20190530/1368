package com.hssystem.mapper.sysUser;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.SafetyParamConfig;
import com.hssystem.vo.sysUser.ImsiStatusVO;
import com.hssystem.vo.sysUser.SafetyParamConfigVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-10-16
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface SafetyParamConfigMapper extends BaseMapper<SafetyParamConfig> {


    List<ImsiStatusVO> imsiList();


    List<SafetyParamConfigVO> selectImsiAndDetails();

}
