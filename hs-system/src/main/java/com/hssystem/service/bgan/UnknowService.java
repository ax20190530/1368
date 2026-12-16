package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.Unknow;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface UnknowService extends IService<Unknow> {
    Unknow handleStrXml(String xmlString, Integer code);

    Unknow insertUnknow(JSONObject userDataSet, Integer code);
}
