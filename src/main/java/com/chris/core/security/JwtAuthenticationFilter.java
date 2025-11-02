package com.chris.core.security;

import com.chris.core.entity.vo.LoginUser;
import com.chris.core.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 该认证过滤器会被注册在靠前的位置，
 * 目的是找到那些“携带了有效身份令牌，但在当前请求处理周期内尚未被认证”的请求，并仅对它们执行一次认证操作。
 *
 * @see TokenService
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        // 认证要做的是，把持久化的用户信息，记录到内存中作为“已登录用户信息”
        // 无状态认证：为了避免昂贵的用户信息 I/O，我们利用 Token，把信息存在客户端。这样只有第一次登录，才会有 I/O 开销
        // 无论是公开端点还是受限端点都会先经过此过滤器，我们只需要对携带了 Token 的请求进行认证
        // 没带 Token，自然解析不出来信息，也就没必要记录到内存中
        // 为了实现登出和主动无效化 Token，我们还是把真正的“已登录用户信息”存在服务端 Redis，token里只有访问 Redis 的 KEY
        LoginUser loginUser = tokenService.getLoginUser(request);
        // 记录到内存，本质上是记录到每个请求独立的安全上下文中。其他过滤器以及具体业务都需要查看这里面的“已登录用户信息”
        // 每次请求来到这里时，安全上下文中通常没有认证信息。
        // 但是如果这里前面有其他认证过滤器，我们在这里不应该覆盖安全上下文里的认证信息
        // 如果请求从一个控制器转发到另一个控制器（内部请求转发），那么安全上下文也不为空，没有必要重复设置
        if (null != loginUser && null == TokenService.getAuthentication()) {
            // 在此对Redis中的会话进行“滑动续期”，模拟传统Session的过期策略。注意：JWT本身若已过期，在getLoginUser阶段就会解析失败，根本无法进入此逻辑。
            // 没有请求 → 不触发过滤器 → 不刷新Redis中的会话TTL → 会话在Redis中自然过期 → 下次请求时无法获取有效会话 → 要求重新登录
            tokenService.refreshLoginUserIfNecessary(loginUser);
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
        // 综上，这里的条件判断，两个条件都为必须，而且不存在顺序问题。没有解析出信息，自然没必要检查安全上下文，这是前提条件。(Redis 内存 I/O已经比 数据库快了）
        chain.doFilter(request, response);
    }
}
