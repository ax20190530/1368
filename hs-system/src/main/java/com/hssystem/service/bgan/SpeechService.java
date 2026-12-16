package com.hssystem.service.bgan;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hssystem.model.bgan.Speech;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author xxxx
 * @since 2024-02-03
 */
public interface SpeechService extends IService<Speech> {
    Speech handleStrXml(String xmlString, Integer code);

    Speech insertSpeech(JSONObject UserDataSet, Integer code);

    List<Speech> selectByIds(List<Long> ids);
}
