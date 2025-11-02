package com.chris.core.security;

import com.alibaba.fastjson2.JSON;
import com.chris.core.entity.Result;
import com.chris.core.enums.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static com.chris.core.util.ServletUtil.renderString;

/**
 * 访问受限端点时， TOKEN解析失败返回未授权
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e) throws IOException {
        String msg = String.format("请求访问：%s，认证失败，无法访问系统资源", request.getRequestURI());
        int code = ResultCode.INVALID_TOKEN.getCode();
        renderString(response, JSON.toJSONString(Result.fail(code, msg)), HttpStatus.UNAUTHORIZED.value());
    }
}