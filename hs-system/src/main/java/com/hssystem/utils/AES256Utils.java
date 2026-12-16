package com.hssystem.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

import static com.hssystem.common.constant.LoggerConstants.SYS_USER;

public class AES256Utils {

    static Logger logger = LoggerFactory.getLogger(SYS_USER);

    private static final String AES_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String UTF_8 = "UTF-8";
    private static final String AES = "AES";


    /**
     * AES CBC 256 加密
     */
    public static byte[] encrypt(byte[] data, String key, String iv) {
        try {
            if (!checkKeyAndIv(key, iv)) return null;
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(UTF_8), AES);
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(UTF_8));
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            return cipher.doFinal(data);
        }catch (Exception e){
            logger.error("AES256Utils encrypt error！key:{},iv:{}",key,iv);
            throw new RuntimeException("AES256Utils encrypt error！");
        }
    }

    /**
     * AES CBC 256 解密
     */
    public static byte[] decrypt(byte[] data, String key, String iv) {
        try {
            if (!checkKeyAndIv(key, iv)) return null;
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(UTF_8), AES);
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(UTF_8));
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            return cipher.doFinal(data);
        } catch (Exception e) {
            logger.error("AES256Utils decrypt error！key:{},iv:{}",key,iv);
            throw new RuntimeException("AES256Utils decrypt error！");
        }
    }

    /**
     * 加密后转 Base64
     */
    public static String encryptToBase64(String data, String key, String iv) {
        try {
            if (!checkKeyAndIv(key, iv)) return null;
            byte[] encrypted = encrypt(data.getBytes(UTF_8), key, iv);
            return Base64.getEncoder().encodeToString(encrypted);
        }catch (Exception e){
            logger.error("AES256Utils encryptToBase64 error！key:{},iv:{}",key,iv);
            throw new RuntimeException("AES256Utils encryptToBase64 error！");
        }
    }

    /**
     * Base64 解密
     */
    public static String decryptFromBase64(String base64Data, String key, String iv) {
        try {
            if (!checkKeyAndIv(key, iv)) return null;
            byte[] decoded = Base64.getDecoder().decode(base64Data);
            byte[] decrypt = decrypt(decoded, key, iv);
            return new String(decrypt, StandardCharsets.UTF_8);
        }catch (Exception e){
            logger.error("AES256Utils decryptFromBase64 error！key:{},iv:{}",key,iv);
            throw new RuntimeException("AES256Utils decryptFromBase64 error！");
        }
    }

    public static Boolean checkKeyAndIv(String key, String iv) {
        if (Objects.isNull(key) || key.length() != 32) {
            logger.error("AES-256 key 必须是 32 字节 key:{}", key);
            return false;
        }
        if (Objects.isNull(iv) || iv.length() != 16) {
            logger.error("IV 必须是 16 字节 IV:{}", iv);
            return false;
        }
        return true;
    }

}
