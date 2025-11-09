package com.chris.core.entity.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.chris.core.entity.po.AuthInfo;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.UserInfo;
import com.chris.core.entity.qo.LoginUserQuery;
import com.chris.core.service.SysAuthService;
import com.chris.core.util.SpringUtil;
import lombok.Data;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

/**
 * 表示当前登录用户的实体，可以理解为 DTO。不是原始的用户信息 UserInfo。
 * <br>
 * 重点是提供给 Spring Security 使用，且这也是 Token 解析的目标
 *
 * @see UserInfo
 * @see LoginUserQuery
 */
@Data
public class LoginUser implements UserDetails {

    private Integer userId;
    private UserInfo userInfo;
    private Long loginTime;  // 时间戳
    private Long expireTime;  // 时间戳
    @JSONField(serialize = false)
    private String shortToken;

    public LoginUser(Integer userId, UserInfo userInfo) {
        this.userId = userId;
        this.userInfo = userInfo;
    }

    @Override
    @JSONField(serialize = false)
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        // 角色权限写入
        Optional.ofNullable(userInfo.getRoles()).ifPresent(roles -> {
            for (Role role : roles) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleCode()));
            }
        });
        // 按钮级权限筛选，写入
        Optional.ofNullable(SpringUtil.getBean(SysAuthService.class)
                .getUserAuthListByType(userId, "3")).ifPresent(authInfos -> {
            for (AuthInfo authInfo : authInfos) {
                authorities.add(new SimpleGrantedAuthority(authInfo.getAuthCode()));
            }
        });
        LoggerFactory.getLogger(getClass()).info("当前登录用户的角色和权限：{}", authorities);
        return authorities;
    }

    @Override
    @JSONField(serialize = false)
    public String getPassword() {
        return userInfo.getUserPwd();
    }

    @Override
    public String getUsername() {
        return userInfo.getUserCode();
    }

    // 提供给前端
    public String getUserName() {
        return userInfo.getUserName();
    }
    // 提供给前端
    public String getUserCode() {
        return getUsername();
    }
}
