package com.hssystem.mapper.sysUser;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.BackupsTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hssystem.vo.SchemaTableInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author xxxx
 * @since 2024-10-18
 */
@Mapper
@DS(DataSourceConstants.SYS_USER)
public interface BackupsTaskMapper extends BaseMapper<BackupsTask> {

    List<SchemaTableInfoVO> selectTable(@Param("schemaName") String schemaName, @Param("tableList") List<String> tableList);

    void selectStreamResultHandler(@Param("tableName") String tableName, @Param("taskBeginTime") Date taskBeginTime,@Param("taskEndTime")  Date taskEndTime,ResultHandler<Map> resultHandler);

    void updateStatusById(@Param("id")Long id,@Param("status")Integer status);



}
