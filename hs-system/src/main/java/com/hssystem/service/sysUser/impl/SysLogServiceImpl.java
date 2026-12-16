package com.hssystem.service.sysUser.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.enums.AppModular;
import com.hssystem.dto.sysUser.SysLogDTO;
import com.hssystem.mapper.sysUser.SysLogMapper;
import com.hssystem.model.sysUser.SysLog;
import com.hssystem.service.sysUser.SysLogService;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-07-02
 */
@Slf4j
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Resource
    SysLogMapper mapper;

    @Override
    public IPage<SysLog> getSysLog(SysLogDTO sysLogDTO) {
        if (sysLogDTO == null) {
            return mapper.selectPage(new Page<>(1, 10), null);
        }

        Page<SysLog> page = new Page<>(sysLogDTO.getPageNum(), sysLogDTO.getPageSize());
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysLog::getCreateTime);

        // 时间
        if (sysLogDTO.getStartTime() != null && sysLogDTO.getEndTime() != null ) {
            wrapper.ge(SysLog::getCreateTime, sysLogDTO.getStartTime());
            wrapper.le(SysLog::getCreateTime, sysLogDTO.getEndTime());
        }

        // 模块
        if (sysLogDTO.getModular() != null && !sysLogDTO.getModular().isEmpty()) {
            List<String> modulars = new ArrayList<>();
            for (int i = 0; i < sysLogDTO.getModular().size(); i++) {
                modulars.add(AppModular.getValue(sysLogDTO.getModular().get(i)));
            }
            wrapper.in(SysLog::getModular, modulars);
        }

        // 级别
        if (sysLogDTO.getLevel() != null &&  !sysLogDTO.getLevel().isEmpty())
            wrapper.in(SysLog::getLevel, sysLogDTO.getLevel());

        // 信息内容
        if (!StringUtils.isNullOrEmpty(sysLogDTO.getMessage()))
            wrapper.like(SysLog::getMessage, sysLogDTO.getMessage());

        // 异常内容
        if (!StringUtils.isNullOrEmpty(sysLogDTO.getException()))
            wrapper.like(SysLog::getException, sysLogDTO.getException());

        return mapper.selectPage(page, wrapper);
    }

    @Override
    public void Add(String modular, String level, String message, String exception) {
        SysLog sysLog = new SysLog();
        sysLog.setException(exception);
        sysLog.setLevel(level);
        sysLog.setMessage(message);
        sysLog.setModular(modular);
        log.info(modular + ":" + level + ":" + message);
        mapper.insert(sysLog);
    }

    @Override
    public List<SysLog> selectSysLogList(String beginTime,String endTime){
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.gt(SysLog::getCreateTime,beginTime).lt(SysLog::getCreateTime,endTime);
        return mapper.selectList(wrapper);

    }
}
