package com.hssystem.mapper.bganAttack;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bganAttack.SignalDataAll;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * VIEW Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-11-01
 */
@DS(DataSourceConstants.BGAN_ATTACK)
public interface SignalDataAllMapper extends BaseMapper<SignalDataAll> {

    List<String> selectImsiList(@Param("queryDTO") TimeQueryDTO queryDTO);


    List<Integer> selectSpotBeamIdList(@Param("queryDTO") TimeQueryDTO queryDTO);

}
