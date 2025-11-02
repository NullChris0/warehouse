package com.chris.core.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.chris.core.entity.vo.LoginUser;
import com.chris.core.enums.ResultCode;
import com.chris.core.exception.ServiceException;
import com.chris.core.util.RedisCache;
import com.chris.core.util.ServletUtil;
import com.chris.core.entity.qo.LoginUserQuery;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;


import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static com.chris.core.constant.Constants.*;

/**
 * JWT并持久化Redis工具类，用作 Token交互
 */
@Component
@Slf4j
public class TokenService {

    @Autowired
    private RedisCache redisCache;

    // 注入配置文件中的warehouse.expire-time属性 -- token的过期时间
    @Value("${jwt.token.tokenExpiration}")
    private Integer expireTime;  // 分钟

    // 注入配置文件中的jwt.token.tokenSecret属性 -- token的密钥
    @Value("${jwt.token.tokenSecret}")
    private String tokenSecret;

    private static final String CLAIM_NAME_USERKEY = "CLAIM_NAME_USER_KEY";
    private static final String CLAIM_NAME_USERNAME = "CLAIM_NAME_USER_NAME";

    /**
     * 根据一个正常登录的 LoginUser VO 实例，创建 token
     */
    public String createTokenWithSign(LoginUser loginUser) {
        loginUser.setShortToken(IdUtil.fastUUID());
        refreshToken(loginUser);
        // 签发的 JWT 中只包含一个 shortToken 属性，真正的用户实体在 Redis
        return Jwts.builder()
                .setIssuedAt(DateUtil.date(loginUser.getLoginTime()))
                .setExpiration(DateUtil.date(loginUser.getExpireTime()))
                .claim(CLAIM_NAME_USERKEY, loginUser.getShortToken())
                .claim(CLAIM_NAME_USERNAME, loginUser.getUserInfo().getUserName())
                .signWith(SignatureAlgorithm.HS256, tokenSecret).compact();
    }

    /**
     * 把已登录用户的实体存入 Redis（类似会话持久化的效果，也是传统 JWT 的增强）
     * <br>
     * 亦可用于刷新已登录用户的过期时间。
     *
     * @see TokenService#expireTime
     */
    public void refreshToken(LoginUser loginUser) {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * ONE_MINUTE_MILLIS);
        // 根据uuid将loginUser缓存
        String userKey = REDIS_TOKEN_KEY + loginUser.getShortToken();
        redisCache.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
    }

    /**
     * 从HTTP请求中提取token。仅在用户身份校验中使用（Authorization 头）
     *
     * @return 当请求没有携带TOKEN或类型不是 Bearer 时，返回空
     */
    @Nullable
    private String getTokenFromRequest(@NonNull HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return bearerToken;
    }

    /**
     * 获取当前请求的用户信息。这仅用于首次登录。对于已登录用户，见 {@link TokenService#getLoginUser()}
     *
     * @return 当前请求的用户信息，可能为null
     */
    @Nullable
    public LoginUser getLoginUser(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (StringUtils.isNotEmpty(token)) {
            try {
                Claims claims = Jwts.parser().setSigningKey(tokenSecret).parseClaimsJws(token).getBody();
                // 解析对应的权限以及用户信息
                // 分别从 Claims 和 Redis 中提取，一旦有误则抛出异常
                String uuid = (String) claims.get(CLAIM_NAME_USERKEY);
                String userKey = REDIS_TOKEN_KEY + uuid;
                // 如果 Redis 里过期了，就算有 JWT 也取不到用户信息
                return redisCache.getCacheObject(userKey);
            } catch (Exception e) {
                log.error("获取用户信息异常'{}'", e.getMessage());
            }
        }
        return null;
    }

    /**
     * 更通用的静态重载方法，可以用于其他业务。对于已登录用户（会话活跃）的请求，直接从安全上下文中取出。
     *
     * @throws ServiceException 如果在当前请求中没有认证信息，抛出401。如果你需要默认行为，请捕获此异常。
     * @see TokenService#getLoginUser(HttpServletRequest)
     */
    public static LoginUser getLoginUser() throws ServiceException {
        try {
            return (LoginUser) Objects.requireNonNull(getAuthentication()).getPrincipal();
        } catch (RuntimeException e) {
            throw new ServiceException(M_AUTH, null, ResultCode.UNAUTHORIZED, e);
        }
    }

    /**
     * 获取一个 HTTP 请求的认证信息
     * <br>
     * 一个无状态请求使用的工作线程与一个 Security Context 绑定，过滤器链利用上下文存储并传递认证信息
     */
    @Nullable
    public static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    /**
     * 对快过期的已登录用户信息刷新过期时间，只要用户活跃，会话就不会过期
     */
    public void refreshLoginUserIfNecessary(LoginUser loginUser) {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= ONE_MINUTE_MILLIS * expireTime) {
            refreshToken(loginUser);
        }
    }

    /**
     * 删除token（登出）
     */
    public void removeToken(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userKey = REDIS_TOKEN_KEY + token;
            redisCache.deleteObject(userKey);
        }
    }
}
