package com.chris.core.security;

import com.alibaba.fastjson2.JSON;
import com.chris.core.entity.Result;
import com.chris.core.enums.ResultCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Serializable;

import static com.chris.core.util.ServletUtil.renderString;

@Component
public class AccessDeniedHandlerImpl implements AccessDeniedHandler, Serializable {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException e)
            throws IOException, ServletException {
        int code = ResultCode.NO_AUTH.getCode(); // CODE_510
        String msg = String.format("请求访问：%s，权限不足，拒绝访问", request.getRequestURI());
        renderString(response, JSON.toJSONString(Result.fail(code, msg)), HttpStatus.FORBIDDEN.value());
    }
}
