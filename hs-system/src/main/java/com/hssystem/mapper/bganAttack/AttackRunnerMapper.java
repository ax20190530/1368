package com.hssystem.mapper.bganAttack;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bganAttack.AttackRunner;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 攻击模式运行记录信息， 包括攻击启停时间， 以及攻击时设备所在位置信息， 配置信息等等 Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-07-04
 */
@Mapper
@DS(DataSourceConstants.BGAN_ATTACK)
public interface AttackRunnerMapper extends BaseMapper<AttackRunner> {

    AttackRunner getAttackRunnerLast();

}
