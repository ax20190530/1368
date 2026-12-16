package com.hssystem.mapper.bganAttack;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bganAttack.AttackChannel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2025-03-06
 */
@Mapper
@DS(DataSourceConstants.BGAN_ATTACK)
public interface AttackChannelMapper extends BaseMapper<AttackChannel> {

}
