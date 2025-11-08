package com.chris.core.exception;

import com.chris.core.enums.ResultCode;
import lombok.Getter;

/**
 * 业务异常定义，交由全局异常处理器统一处理（包含日志）。
 * @see GlobalExceptionHandler
 */
@Getter
public class ServiceException extends RuntimeException {
    /**
     * 所属模块
     */
    private final String module;

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误码对应的参数
     */
    private final transient Object[] args;


    public ServiceException(String module, Integer code, String defaultMessage, Throwable cause, Object... args) {
        super(defaultMessage, cause); // 将 message 传递给父类，这样 getMessage() 就能获取到它
        this.module = module;
        this.code = code;
        this.args = args;
    }

    public ServiceException(String module, ResultCode enumCode, Throwable cause, Object... args) {
        this(module, enumCode.getCode(), enumCode.getMessage(), cause, args);
    }

}
