package com.hssystem.service.sysUser;

import com.hssystem.model.sysUser.TcpInput;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-11-25
 */
public interface TcpInputService extends IService<TcpInput> {

    String getDataByType(String beginDate);

}
