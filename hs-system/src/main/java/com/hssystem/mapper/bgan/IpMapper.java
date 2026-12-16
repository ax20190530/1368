package com.hssystem.mapper.bgan;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.bgan.Ip;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.session.ResultHandler;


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
public interface IpMapper extends BaseMapper<Ip> {


    void selectStreamResultHandler(ResultHandler<Ip> resultHandler);


}
