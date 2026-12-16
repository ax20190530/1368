package com.hssystem.utils;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hssystem.vo.bganAttack.AttackRunnerVO;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
public class TokenTool {

    //加密的字符串,相当于签名
    private static final String SIGN_TOKEN_KEY = "HS_TOKEN";

    /**
     * 将用户信息加密
     * */
    public static String encoder(String userInfo) {
        if (StringUtils.isEmpty(userInfo)) {
            return null;
        }
        Base64.Encoder encoder = Base64.getEncoder();
        String singnatureBase64 = encoder.encodeToString(SIGN_TOKEN_KEY.getBytes(StandardCharsets.UTF_8));
        String s = encoder.encodeToString(userInfo.getBytes());
        return singnatureBase64 + s;
    }


    /**
     * 根据Token获取用户信息  解码字符串
     */
    public static String decoder(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        try {
            Base64.Encoder encoder = Base64.getEncoder();
            String singnatureBase64 = encoder.encodeToString(SIGN_TOKEN_KEY.getBytes());
            token = token.replaceFirst(singnatureBase64, "");
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] decode = decoder.decode(token);
            return new String(decode, StandardCharsets.UTF_8);
        }catch (Exception e){
            log.error("TokenTool decoder Exception",e);
            return "";
        }

    }

    public static String getToken(AttackRunnerVO userToken){
        return encoder(JSON.toJSONString(userToken));
    }

    /**
     * 根据Token获取用户信息对象
     *
     * @param token
     * @return
     */
    public static <T> T getUserToken(String token, Class<T> clazz) {
        try {
            if (token == null || token.isEmpty())return null;
            String userStr = decoder(token);
            JSONObject jsonObject = JSONObject.parseObject(userStr);
            return JSONObject.toJavaObject(jsonObject, clazz);
        } catch (Exception e) {
            log.error("TokenTool getUserToken Exception",e);
            return null;
        }
    }

    public static String getToken(Object object){
        return encoder(JSON.toJSONString(object));
    }

}
