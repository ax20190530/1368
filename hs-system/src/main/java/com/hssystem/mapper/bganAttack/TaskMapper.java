package com.hssystem.mapper.bganAttack;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bganAttack.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-03-25
 */
@Mapper
@DS(DataSourceConstants.BGAN_ATTACK)
public interface TaskMapper extends BaseMapper<Task> {

    List<String> selectTaskIdByWeaponTaskIdList(@Param("weaponTaskId") Integer weaponTaskId);

}
