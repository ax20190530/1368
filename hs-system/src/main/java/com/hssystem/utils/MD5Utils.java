package com.hssystem.utils;

import org.apache.commons.codec.digest.DigestUtils;

public class MD5Utils {
    public static String md5(String src){
        return DigestUtils.md5Hex(src);
    }
}
