package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.G3Fax;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface G3FaxService extends IService<G3Fax> {
    G3Fax handleStrXml(String xmlString, Integer code);

    G3Fax handleG3Fax(JSONObject userDataSet, Integer code);

}
