package com.chris.core.entity.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.chris.core.entity.po.AuthInfo;
import com.chris.core.entity.po.UserInfo;
import com.chris.core.entity.qo.LoginUserQuery;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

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
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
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
