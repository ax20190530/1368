package com.hssystem.service.sysUser.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hssystem.common.constant.DataSourceConstants;
import com.hssystem.dto.sysUser.WebTableConfigDTO;
import com.hssystem.mapper.sysUser.WebTableConfigMapper;
import com.hssystem.model.sysUser.WebTableConfig;
import com.hssystem.service.sysUser.WebTableConfigService;
import com.hssystem.utils.BeanUtils;
import com.hssystem.utils.StringUtils;
import org.springframework.stereotype.Service;


@Service
@DS(DataSourceConstants.SYS_USER)
public class WebTableConfigImpl extends ServiceImpl<WebTableConfigMapper, WebTableConfig> implements WebTableConfigService {


    @Override
    public void save(WebTableConfigDTO saveDTO) {
        WebTableConfig webTableConfig = BeanUtils.copBean(saveDTO, WebTableConfig.class);
        LambdaUpdateWrapper<WebTableConfig>  wrapper = new LambdaUpdateWrapper();
        wrapper.set(WebTableConfig::getField,saveDTO.getField());
        wrapper.eq(StringUtils.isNotEmpty(saveDTO.getTableId()),WebTableConfig::getTableId,saveDTO.getTableId());


        this.saveOrUpdate(webTableConfig,wrapper);
    }

    @Override
    public WebTableConfig selectList(WebTableConfigDTO queryDTO) {

        LambdaQueryWrapper<WebTableConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getTableId() != null,WebTableConfig::getTableId,queryDTO.getTableId());
        return this.getOne(wrapper);
    }
}
