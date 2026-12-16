package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.Ip;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface IpService extends IService<Ip> {
    Ip handleStrXml(String xmlString, Integer code);

    Ip handleIp(JSONObject userDataSet, Integer code);

    List<Ip> selectByIds(List<Long> ids);
}
