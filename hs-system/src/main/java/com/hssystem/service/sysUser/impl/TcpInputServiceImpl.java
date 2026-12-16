package com.hssystem.service.sysUser.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.model.sysUser.TcpInput;
import com.hssystem.mapper.sysUser.TcpInputMapper;
import com.hssystem.service.sysUser.TcpInputService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-25
 */
@Service
@DS(DataSourceConstants.SYS_USER)
public class TcpInputServiceImpl extends ServiceImpl<TcpInputMapper, TcpInput> implements TcpInputService {

    @Override
    public String getDataByType(String beginDate) {
        return baseMapper.getDataByType(beginDate);
    }
}
