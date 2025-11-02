package com.chris.core.security;

import com.chris.core.entity.Result;
import com.chris.core.enums.ResultCode;
import com.chris.core.service.TokenService;
import com.chris.core.entity.vo.LoginUser;

import java.io.IOException;

import com.chris.core.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import com.alibaba.fastjson2.JSON;

@Configuration
public class LogoutSuccessHandlerImpl implements LogoutSuccessHandler {
    @Autowired
    private TokenService tokenService;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (null != loginUser) {
            tokenService.removeToken(loginUser.getShortToken());
        }
        ServletUtil.renderString(response, JSON.toJSONString(Result.ok(null)), HttpStatus.OK.value());
    }
}
