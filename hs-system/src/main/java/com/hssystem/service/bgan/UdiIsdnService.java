package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.UdiIsdn;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface UdiIsdnService extends IService<UdiIsdn> {
    UdiIsdn handleStrXml(String xmlString, Integer code);

    UdiIsdn insertUdiIsdn(JSONObject userDataSet, Integer code);
}
