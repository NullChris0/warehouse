package com.chris.core.controller;

import com.chris.core.annotation.Log;
import com.chris.core.entity.vo.LoginUser;
import com.chris.core.service.SysAuthService;
import com.chris.core.service.SysLoginService;
import com.chris.core.service.TokenService;
import com.chris.core.util.RedisCache;
import com.chris.core.entity.qo.LoginUserQuery;
import com.chris.core.constant.Constants;
import com.chris.core.entity.Result;
import com.chris.core.util.ServletUtil;
import com.google.code.kaptcha.Producer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Tag(name = "认证接口", description = "登录、注册、验证码等接口")
@RestController
public class SysAuthController {

    @Resource(name = "captchaProducer")
    private Producer producer;  // 已注册的谷歌验证码生产者

    @Autowired
    SysAuthService authService;

    @Autowired
    RedisCache redisCache;

    @Autowired
    TokenService tokenService;

    @Autowired
    private SysLoginService sysLoginService;

    /**
     * 图形验证码接口，设置了一分钟超时（从Redis中删除），Redis服务不可用时，抛出异常
     */
    @GetMapping("/captcha/captchaImage")
    @Operation(summary = "获取验证码", description = "获取验证码")
    public void captchaImage(HttpServletResponse resp) throws IOException {
        ServletUtil.setImgHeader(resp);
        String code = producer.createText();
        String captchaKey = Constants.REDIS_AUTH_KEY + code;
        redisCache.setCacheObject(captchaKey, code, 1, TimeUnit.MINUTES);
        ImageIO.write(producer.createImage(code), "jpg", resp.getOutputStream());
    }

    /**
     * 公开的登录 API 接口，提供登录表单的信息。具体逻辑在 {@link SysAuthService}
     */
    @PostMapping("/login")
    @Operation(summary = "登录", description = "登录接口，将token作为响应体返回")
    @Log(title = "用户登录")
    public Result<String> login(@RequestBody LoginUserQuery user) {
        String token = sysLoginService.login(user);
        return Result.ok(token);
    }

    @Operation(summary = "获取当前登录用户")
    @GetMapping("curr-user")
    public Result<LoginUser> currentUser() {
        return Result.ok(TokenService.getLoginUser());
    }

}
