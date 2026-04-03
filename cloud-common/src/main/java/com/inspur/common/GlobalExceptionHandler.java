package com.inspur.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 用于统一处理项目中抛出的异常，返回标准的 Result 对象
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理所有 Exception 异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("系统发生未知异常：", e);
        return Result.error(500, "系统繁忙，请稍后再试！");
    }

    /**
     * 处理 RuntimeException 业务异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        log.error("业务运行时异常：", e);
        return Result.error(400, e.getMessage());
    }
}