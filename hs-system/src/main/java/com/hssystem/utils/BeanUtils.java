package com.hssystem.utils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Bean 工具类
 *
 * @author xv.mengweiyi
 */
public class BeanUtils {

    public static void copyProperties(Object source, Object target) {
        org.springframework.beans.BeanUtils.copyProperties(source,target);
    }


    /**
     * 拷贝单个对象
     * @param source
     * @param clazz
     * @param <V>
     * @return
     */
    public static <V> V copBean(Object source, Class<V> clazz) {
        // 创建目标对象 实现属性拷贝
        V result = null;
        try {
            result = clazz.newInstance();
            org.springframework.beans.BeanUtils.copyProperties(source,result);
//            copyBeanProp(source,result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 拷贝对象集合
     * @param list
     * @param clazz
     * @param <O>
     * @param <V>
     * @return
     */
    public static <O,V> List<V> copBeanList(List<O> list,Class<V> clazz){
        return list.stream().map(o -> copBean(o,clazz)).collect(Collectors.toList());
    }

    /**
     * 拷贝对象（源对象字段为空不进行覆盖）
     * @param source    源对象
     * @param target    目标对象
     * @throws IllegalAccessException
     */
    public static void copNotNullField(Object source, Object target) throws IllegalAccessException {
        Class<?> aClass = source.getClass();
        Field[] declaredFields = aClass.getDeclaredFields();

        for (Field field : declaredFields) {
            field.setAccessible(true);
            Object value = field.get(source);
            if (Objects.isNull(value)){
                continue;
            }
            try {
                Field targetField = target.getClass().getDeclaredField(field.getName());
                targetField.setAccessible(true);
                targetField.set(target,value);
            }catch (Exception e){
                // 字段不存在或者类型不匹配，继续映射
            }
        }
    }

}
