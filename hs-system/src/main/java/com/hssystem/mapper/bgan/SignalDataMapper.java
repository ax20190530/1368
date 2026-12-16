package com.hssystem.mapper.bgan;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bgan.SignalData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
@Mapper
@DS(DataSourceConstants.BGAN)
public interface SignalDataMapper extends BaseMapper<SignalData> {

    List<String> selectImsiList(@Param("queryDTO") TimeQueryDTO queryDTO);


    List<Integer>selectSpotBeamIdList(@Param("queryDTO") TimeQueryDTO queryDTO);


}
