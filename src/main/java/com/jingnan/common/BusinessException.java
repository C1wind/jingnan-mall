package com.jingnan.common;

/**
 * 业务异常：用于向前端展示可读的中文提示。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}


