package com.hssystem.common.base;

import com.hssystem.common.constant.Constants;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.io.Serializable;

/**
 * 控制层通用返回结果
 * @author zjz
 */
@Getter
@EqualsAndHashCode
public class CommonResult<T> implements Serializable {
    private long code;
    private T data;
    private String msg;

    private CommonResult(long code, T data, String msg) {
        this.code = code;
        this.data = data;
        this.msg = msg;
    }

    public static <T> CommonResult<T> success() {
        return new CommonResult<>(Constants.SUCCESS, null, "操作成功");
    }

    public static <T> CommonResult<T> success(String msg) {
        return new CommonResult<>(Constants.SUCCESS, null, msg);
    }

    public static <T> CommonResult<T> success(T data, String msg) {
        return new CommonResult<>(Constants.SUCCESS, data, msg);
    }

    public static <T> CommonResult<T> success(T data) {
        return new CommonResult<>(Constants.SUCCESS, data, "");
    }

    public static <T> CommonResult<T> error() {
        return new CommonResult<>(Constants.FAIL, null, "");
    }

    public static <T> CommonResult<T> error(String msg) {
        return new CommonResult<>(Constants.FAIL, null, msg);
    }

    public static <T> CommonResult<T> error(long code, String msg) {
        return new CommonResult<>(code, null, msg);
    }

    public static <T> CommonResult<T> error(long code,T data, String msg) {
        return new CommonResult<>(code, data, msg);
    }

}

