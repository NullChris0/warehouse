package com.chris.core.exception;

import com.chris.core.entity.Result;
import com.chris.core.enums.ResultCode;
import io.lettuce.core.RedisConnectionException;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice // @RestControllerAdvice 包含了 @ControllerAdvice 和 @ResponseBody
@Slf4j
@Hidden  // Knife4j 新版兼容
public class GlobalExceptionHandler {
    /**
     * 处理业务异常 (ServiceException)
     * HTTP 状态码通常是 200 OK，通过 body 中的 code 区分业务成功或失败
     */
    @ExceptionHandler(ServiceException.class)
    @ResponseStatus(HttpStatus.OK) // 业务异常返回200，前端根据code处理
    public Result<Void> handleServiceException(ServiceException ex) {
        // 使用 ex.getMessage() 而不是 ex.toString()
        log.warn("业务异常: code={}, message={}, module={}", ex.getCode(), ex.getMessage(), ex.getModule(), ex);
        // 直接使用 ServiceException 中的 code 和 message 构建返回结果
        return Result.fail(ex.getCode(), ex.getMessage());
    }
    /**
     * 处理 Redis 连接等相关异常
     * 这种是系统级错误，应返回 500
     */
    @ExceptionHandler({RedisConnectionException.class, RedisSystemException.class, RedisConnectionFailureException.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 系统级错误，返回500
    public Result<Void> handleRedisException(Exception ex) {
        // 记录完整的异常堆栈
        log.error("Redis服务异常: ", ex);
        // 返回给前端统一的错误结构
        return Result.fail(ResultCode.SYS_ERROR.getCode(), "服务器缓存服务异常，请稍后重试");
    }
    /**
     * 处理其他所有未捕获的异常 (最后的防线)
     * 例如：NullPointerException, IllegalArgumentException 等
     * 这种是未预料到的系统级错误，应返回 500
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 系统级错误，返回500
    public Result<Void> handleAllUncaughtException(Exception ex) {
        // 记录完整的异常堆栈
        log.error("未捕获的系统内部错误: ", ex);
        // 返回给前端统一、模糊的错误提示，避免暴露过多细节
        return Result.fail(ResultCode.SYS_ERROR_ADMIN);
    }
    /**
     * 捕获 Spring-Security 抛出的权限不足异常（包括 AuthorizationDeniedException）
     * POV: 这是针对方法级别注解(@PreAuthorize)而言的，方法级别鉴权抛出的未授权异常
     * 是脱离SpringSecurity过滤器链的，所以不会被AccessDeniedHandler处理
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleAccessDenied(AccessDeniedException ex) {
        return Result.fail(ResultCode.NO_AUTH);
    }
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNoResourceFoundException(NoResourceFoundException ex) {
        log.warn("资源未找到: {}", ex.getMessage());
        return Result.fail(ResultCode.NOT_FOUND);
    }
}
