package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.Sms;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface SmsService extends IService<Sms> {
    Sms handleStrXml(String xmlString, Integer code);

    Sms insertSms(JSONObject userDataSet, Integer code);

    List<Sms> selectByIds(List<Long> ids);
}
