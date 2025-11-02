package com.chris.core.enums;

import lombok.Getter;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 纯业务代码，请分辨与 HTTP 标准响应状态码的区别
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    SUCCESS_0(0, "操作成功"),
    CREATED(201, "请求成功创建资源"),
    NO_CONTENT(204, "请求成功无返回内容"),
    
    BAD_REQUEST(400, "请求数据错误"),
    UNAUTHORIZED(401, "没有授权请登录"),
    FORBIDDEN(403, "拒绝访问"),
    NOT_FOUND(404, "资源不存在"),
    
    SYS_ERROR(500, "操作失败"),
    SERVICE_ERROR(501, "业务错误"),
    LOGIN_FAILED(502, "登录失败，可能是账户或密码错误"),
    CAPTCHA_FAILED(503, "验证码错误或已超时"),
    IS_DELETED(504, "登录失败，该用户已被删除"),
    UNAVAILABLE(505, "用户或资源暂不可用"),
    NO_AUTH(510, "无访问授权"),
    INVALID_TOKEN(520, "身份令牌失效或者账号异地登录"),
    SYS_ERROR_ADMIN(530, "系统错误，请与管理员联系");

    private final Integer code;
    private final String message;
    private static final Map<String, ResultCode> mappings = new HashMap<>(16);

    static {
        for (ResultCode r : values()) {
            mappings.put(String.valueOf(r.code), r);
        }
    }

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 通过 Code 值获取枚举实例，默认值必须是 200 或 500。
     */
    public static ResultCode resolve(@NonNull Integer code, @NonNull Integer defaultCode) {
        return Optional.ofNullable(mappings.get(String.valueOf(code)))
                .orElse(mappings.get(String.valueOf(defaultCode)));
    }

    public boolean matches(Integer code) {
        return (this == resolve(code, 200));
    }
}
