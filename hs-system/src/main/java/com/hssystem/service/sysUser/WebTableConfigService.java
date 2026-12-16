package com.hssystem.service.sysUser;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.dto.sysUser.WebTableConfigDTO;
import com.hssystem.model.sysUser.WebTableConfig;


/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-08-07
 */

public interface WebTableConfigService extends IService<WebTableConfig> {

    void save(WebTableConfigDTO saveDTO);

    WebTableConfig selectList(WebTableConfigDTO queryDTO);

}
