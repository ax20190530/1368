package com.hssystem.mapper.bganAttack;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bganAttack.AttackRunnerStatus;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-07-19
 */
@Mapper
@DS(DataSourceConstants.BGAN_ATTACK)
public interface AttackRunnerStatusMapper extends BaseMapper<AttackRunnerStatus> {

}
