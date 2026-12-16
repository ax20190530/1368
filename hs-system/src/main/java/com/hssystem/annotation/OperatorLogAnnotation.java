package com.hssystem.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 自定义用户日志注解
 *
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Documented
@Component
public @interface OperatorLogAnnotation {
    String value() default "";
}
