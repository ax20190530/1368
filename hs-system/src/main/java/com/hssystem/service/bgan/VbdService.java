package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.Vbd;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface VbdService extends IService<Vbd> {
    Vbd handleStrXml(String xmlString, Integer code);

    Vbd insertVbd(JSONObject userDataSet, Integer code);
}
