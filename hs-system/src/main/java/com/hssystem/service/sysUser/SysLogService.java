package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.sysUser.SysLogDTO;
import com.hssystem.model.sysUser.SysLog;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
public interface SysLogService extends IService<SysLog> {

    /**
     * 查询系统日志
     * @param sysLogDTO 系统日志查询信息
     * @return 系统日志集合
     */
    IPage<SysLog> getSysLog(SysLogDTO sysLogDTO);

    /**
     * 插入系统日志
     * @param modular  模块ID
     * @param level   等级
     * @param message   信息内容
     * @param exception 异常
     */
    void Add(String modular, String level, String message, String exception);

    List<SysLog> selectSysLogList(String beginTime,String endTime);

}
