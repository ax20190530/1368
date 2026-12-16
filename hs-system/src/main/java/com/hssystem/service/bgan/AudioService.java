package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.Audio;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface AudioService extends IService<Audio> {

    Audio handleStrXml(String xmlString,Integer code);

    Audio handleAudio(JSONObject userDataSet, Integer code);

}
