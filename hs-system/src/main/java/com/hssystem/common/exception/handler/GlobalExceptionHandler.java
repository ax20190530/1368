package com.hssystem.common.exception.handler;

import com.hssystem.common.base.CommonResult;
import com.hssystem.common.exception.BusinessException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler
    public CommonResult<String> handleError(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        return CommonResult.error(Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public CommonResult<Void> handleBusinessException(BusinessException e) {
        return CommonResult.error(e.getMessage());
    }

}
