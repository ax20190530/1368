package com.hssystem.mapper.bgan;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.bgan.TimeQueryDTO;
import com.hssystem.model.bgan.MessageView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * VIEW Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-03-13
 */
@Mapper
@DS(DataSourceConstants.BGAN)
public interface MessageViewMapper extends BaseMapper<MessageView> {


    List<Integer> selectSpotBeamIdList(@Param("queryDTO") TimeQueryDTO queryDTO);

}
