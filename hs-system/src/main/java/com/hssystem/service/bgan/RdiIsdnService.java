package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.RdiIsdn;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface RdiIsdnService extends IService<RdiIsdn> {
    RdiIsdn handleStrXml(String xmlString, Integer code);

    RdiIsdn handleRdiIsdn(JSONObject userDataSet, Integer code);
}
