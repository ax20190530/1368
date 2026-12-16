package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.system.SysConfig;
import com.hssystem.vo.SchemaTableInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-07-15
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface SysConfigMapper extends BaseMapper<SysConfig> {


    List<SchemaTableInfoVO> selectTable(@Param("schemaName") String schemaName,@Param("tableList") List<String> tableList);

}
