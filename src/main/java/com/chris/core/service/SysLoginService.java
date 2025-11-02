package com.chris.core.service;

import com.chris.core.entity.qo.LoginUserQuery;
import com.chris.core.entity.vo.LoginUser;
import com.chris.core.enums.ResultCode;
import com.chris.core.exception.ServiceException;
import com.chris.core.security.AuthenticationContextHolder;
import com.chris.core.util.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import static com.chris.core.constant.Constants.M_AUTH;
import static com.chris.core.constant.Constants.REDIS_AUTH_KEY;

@Service
public class SysLoginService {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    TokenService tokenService;

    /**
     * 系统登录实现。认证与授权。
     *
     * @return JWT TOKEN
     */
    public String login(LoginUserQuery loginUserQuery) {
        validateCaptcha(loginUserQuery);
        Authentication authentication;
        try {
            // 把账户和密码封装好，交给 loadUserByUsername 方法验证。
            UsernamePasswordAuthenticationToken rawAuthentication =
                    new UsernamePasswordAuthenticationToken(loginUserQuery.getUserCode(), loginUserQuery.getUserPwd());
            AuthenticationContextHolder.setContext(rawAuthentication);
            authentication = authenticationManager.authenticate(rawAuthentication);
        } catch (BadCredentialsException e) {
            throw new ServiceException(M_AUTH, null, ResultCode.LOGIN_FAILED, e);
        } catch (AuthenticationException e) {
            // loadUserByUsername 会抛出具体业务异常，但到这里会被封装一层，在这里继承它们的信息
            // TODO: 不是很优雅的强行拆包
            if (e.getCause() instanceof ServiceException ex) {
                throw new ServiceException(M_AUTH, null, ex.getCode(), ex.getMessage(), ex.getCause());
            } else {
                throw new RuntimeException(e.getCause());
            }
        } finally {
            AuthenticationContextHolder.clearContext();
        }
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        return tokenService.createTokenWithSign(loginUser);
    }

    /**
     * 校验登录表单中的图形验证码。验证码本身即为 KEY。
     */
    private void validateCaptcha(LoginUserQuery query) {
        String captchaKey = REDIS_AUTH_KEY + query.getVerificationCode();
        if (redisCache.getCacheObject(captchaKey) == null) {
            throw new ServiceException(M_AUTH, null, ResultCode.CAPTCHA_FAILED, null);
        }
        redisCache.getCacheObject(captchaKey);
    }
}
