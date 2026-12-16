package com.hssystem.mapper.bgan;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bgan.SimCardInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.vo.bgan.ImsiBUserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-11-06
 */
@Mapper
@DS(DataSourceConstants.BGAN)
public interface SimCardInfoMapper extends BaseMapper<SimCardInfo> {

    List<String> selectImsiGroupImsi();


    List<ImsiBUserVO> selectImsiAndBUser();

    List<Integer> bUserIdListByImsiList(@Param("imsiList") List<String> imsiList);


}
