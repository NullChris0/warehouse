package com.chris.core.entity;

import com.chris.core.enums.ResultCode;

import java.util.Objects;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 全局统一返回结果类
 */
@Setter
@Getter
@Accessors(chain = true)
public class Result<T> {
    // 返回码
    private Integer code;
    // 返回消息
    private String message;
    // 返回数据
    private T data;

    private Result() {
    }

    /**
     * 返回纯数据
     */
    protected static <T> Result<T> build(T data) {
        Result<T> result = new Result<>();
        if (data != null)
            result.setData(data);
        return result;
    }

    /**
     * 返回数据和自定义返回实体
     */
    public static <T> Result<T> build(T body, ResultCode resultCode) {
        Result<T> result = build(body);
        result.setCode(resultCode.getCode());
        result.setMessage(resultCode.getMessage());
        return result;
    }

    /**
     * 返回数据和 {@link ResultCode#SUCCESS}
     */
    public static <T> Result<T> ok(T data) {
        return build(data, ResultCode.SUCCESS);
    }

    /**
     * 返回 {@link ResultCode#NO_CONTENT}
     */
    public static <T> Result<T> ok() {
        return build(null, ResultCode.SUCCESS_0);
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode.getCode(), resultCode.getMessage());
    }

    public boolean isOk() {
        Integer c = this.code;
        return c != null
                && (Objects.equals(c, ResultCode.SUCCESS.getCode())
                || Objects.equals(c, ResultCode.SUCCESS_0.getCode()));
    }
}