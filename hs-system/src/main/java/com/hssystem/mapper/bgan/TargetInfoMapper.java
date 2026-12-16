package com.hssystem.mapper.bgan;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bgan.TargetInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-06-14
 */
@Mapper
@DS(DataSourceConstants.BGAN)
public interface TargetInfoMapper extends BaseMapper<TargetInfo> {

}
