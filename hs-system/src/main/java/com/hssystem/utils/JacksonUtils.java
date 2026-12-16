package com.hssystem.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

public class JacksonUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // 设置时区
        objectMapper.setTimeZone(TimeZone.getDefault());
        // 设置日期格式
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        // 忽略未知属性
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 忽略空bean转json的错误
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 序列化时忽略null值
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        // 支持Java8时间类型
        objectMapper.registerModule(new JavaTimeModule());
        // 禁用日期转时间戳
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    }

    /**
     * 将对象转换为JSON字符串
     */
    public static String toJson(Object obj) {
        try {
            if (Objects.isNull(obj))return null;
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("对象转JSON字符串失败", e);
        }
    }

    /**
     * 将JSON字符串转换为指定类型的对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            if (Objects.isNull(json) || Objects.isNull(clazz))return null;
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("JSON字符串转对象失败", e);
        }
    }

    /**
     * 将JSON字符串转换为复杂类型（如List、Map等）
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            if (Objects.isNull(json) || Objects.isNull(typeReference))return null;
            return objectMapper.readValue(json, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("JSON字符串转复杂对象失败", e);
        }
    }

    /**
     * 将JSON字符串转换为List集合
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> clazz) {
        JavaType javaType = objectMapper.getTypeFactory().constructParametricType(List.class, clazz);
        try {
            if (Objects.isNull(json) || Objects.isNull(clazz))return null;
            return objectMapper.readValue(json, javaType);
        } catch (IOException e) {
            throw new RuntimeException("JSON字符串转List失败", e);
        }
    }

    /**
     * 将对象转换为美化格式的JSON字符串（便于阅读）
     */
    public static String toPrettyJson(Object obj) {
        try {
            if (Objects.isNull(obj))return null;
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("对象转美化JSON字符串失败", e);
        }
    }

    /**
     * 将JSON字符串转换为Java对象（宽松模式，允许单引号、无引号等）
     */
    public static <T> T fromJsonLenient(String json, Class<T> clazz) {
        try {
            if (Objects.isNull(json) || Objects.isNull(clazz))return null;
            ObjectMapper lenientMapper = new ObjectMapper();
            lenientMapper.configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
            lenientMapper.configure(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
            return lenientMapper.readValue(json, clazz);
        } catch (IOException e) {
            throw new RuntimeException("宽松模式JSON字符串转对象失败", e);
        }
    }

    /**
     * 对象深拷贝
     */
    public static <T> T deepCopy(T obj, Class<T> clazz) {
        if (Objects.isNull(obj) || Objects.isNull(clazz))return null;
        return fromJson(toJson(obj), clazz);
    }

    public static <T> T convertValue(Object obj, Class<T> clazz) {
        try {
            if (Objects.isNull(obj) || Objects.isNull(clazz))return null;
            return objectMapper.convertValue(obj, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Object转对象失败", e);
        }
    }
}