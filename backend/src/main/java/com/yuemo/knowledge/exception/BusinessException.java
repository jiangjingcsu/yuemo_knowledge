package com.yuemo.knowledge.exception;

import com.yuemo.knowledge.constant.ResultCode;

/**
 * 业务异常类
 */
public class BusinessException extends BaseException {

    public BusinessException(String message) {
        super(ResultCode.ERROR.getCode(), message);
    }

    public BusinessException(Integer code, String message) {
        super(code, message);
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode);
    }

    public BusinessException(ResultCode resultCode, String customMessage) {
        super(resultCode, customMessage);
    }
}
