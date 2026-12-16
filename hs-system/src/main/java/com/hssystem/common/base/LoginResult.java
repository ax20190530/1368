package com.hssystem.common.base;

import com.hssystem.common.constant.Constants;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;

/**
 * 控制层通用返回结果
 * @author sushengbuyu
 * @date 2018/9/5 16:03
 */
@Getter
@EqualsAndHashCode
public class LoginResult<T> implements Serializable {
    private long code;
    private T data;
    private String msg;
    private String token;

    private LoginResult() {
    }

    private LoginResult(long code, T data, String msg, String token) {
        this.code = code;
        this.data = data;
        this.msg = msg;
        this.token = token;
    }

    public static <T> LoginResult<T> success() {
        return new LoginResult<>(Constants.SUCCESS, null, "操作成功",null);
    }

    public static <T> LoginResult<T> success(String msg) {
        return new LoginResult<>(Constants.SUCCESS, null, msg,null);
    }

    public static <T> LoginResult<T> success(T data,String token) {
        return new LoginResult<>(Constants.SUCCESS, data, "",token);
    }

    public static <T> LoginResult<T> error() {
        return new LoginResult<>(Constants.FAIL, null, "",null);
    }

    public static <T> LoginResult<T> error(String msg) {
        return new LoginResult<>(Constants.FAIL, null, msg,null);
    }

    public static <T> LoginResult<T> error(long code, String msg) {
        return new LoginResult<>(code, null, msg,null);
    }

}

