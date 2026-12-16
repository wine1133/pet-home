package com.pethome.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBiz(BizException e) { return ApiResponse.error(e.getCode(), e.getMessage()); }
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleOther(Exception e) {
        e.printStackTrace();
        return ApiResponse.error(500, e.getMessage() == null ? "服务器开小差了" : e.getMessage());
    }
}
