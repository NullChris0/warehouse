package com.chris.core.service;

import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.constant.Constants;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.qo.UserInfoQuery;
import com.chris.core.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.entity.po.UserInfo;
import com.chris.core.entity.vo.LoginUser;
import com.chris.core.enums.ResultCode;
import com.chris.core.exception.ServiceException;
import com.chris.core.mapper.UserInfoMapper;
import com.chris.core.security.AuthenticationContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.chris.core.constant.Constants.*;


@Service
@Slf4j
@RequiredArgsConstructor
public class SysUserService extends ServiceImpl<UserInfoMapper, UserInfo> implements UserDetailsService, IService<UserInfo> {

    private final UserInfoMapper userInfoMapper;
    private final UserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String userCode) throws UsernameNotFoundException {
        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getUserCode, userCode);
        UserInfo userInfo = userInfoMapper.selectOne(wrapper);
        if (null == userInfo) {
            log.info("登录用户：{} 不存在.", userCode);
            throw new ServiceException(M_AUTH, ResultCode.LOGIN_FAILED, null);
        } else if (userInfo.getIsDelete().equals("1")) {
            log.info("登录用户：{} 已被删除.", userCode);
            throw new ServiceException(M_AUTH, ResultCode.IS_DELETED, null);
        } else if (userInfo.getUserState().equals(USER_STATE_NOT_PASS)) {
            log.info("登录用户：{} 未审核.", userCode);
            throw new ServiceException(M_AUTH, ResultCode.UNAVAILABLE, null);
        }
        userInfo.setRoles(selectSingleUserRoles(userInfo.getUserId()));
        validatePassword(userInfo);
        return createLoginUser(userInfo);
    }

    /**
     * 校验密码，否则抛出异常。注意，这里可以拓展自定义校验逻辑。
     * <br>
     * 如果没有自定义逻辑，则不推荐在 {@link UserDetailsService#loadUserByUsername(String)} 中手动调用，
     * 框架在获取到用户后会自己在 {@link AuthenticationProvider#authenticate(Authentication)} 中调用注册过的密码校验器
     */
    private void validatePassword(UserInfo user) {
        Authentication rawAuthentication = AuthenticationContextHolder.getContext();
        String password = rawAuthentication.getCredentials().toString();
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(password, user.getUserPwd())) {
            throw new ServiceException(M_AUTH, ResultCode.LOGIN_FAILED, null);
        }
    }

    public UserDetails createLoginUser(UserInfo user) {
        return new LoginUser(user.getUserId(), user);
    }

    public IPage<UserInfo> selectUserInfoPage(UserInfo query, Boolean isExport) {
        IPage<UserInfo> page = PageDomain.buildFromRequest().toPage();
        if (Boolean.TRUE.equals(isExport)) {
            page.setSize(Long.MAX_VALUE);
        }
        QueryWrapper<UserInfo> wrapper = new QueryWrapper<>();
        // 自己的查询方法要加删除过滤
        Map<String, Object> eqS = MapUtil.<String, Object>builder()
                .put("u.user_code", query.getUserCode())
                .put("u.user_state", query.getUserState())
                .put("u.user_type", query.getUserType())
                .put("u.is_delete", 0)
                .build();
        // 重点：过滤多个空查询参数，MyBatis自带了这个功能，而且很方便
        wrapper.allEq(true, eqS, false);
        IPage<UserInfo> users = userInfoMapper.selectDefaultPage(page, wrapper);
        // 为角色属性赋值
        List<Integer> userIds = users.getRecords().stream()
                .map(UserInfo::getUserId)
                .toList();
        if (!userIds.isEmpty()) {
            Map<Integer, List<Role>> roles = selectRoleByUserIds(userIds);
            users.getRecords().forEach(user ->
                    user.setRoles(roles.getOrDefault(user.getUserId(), Collections.emptyList())));
        }
        return users;
    }

    private Map<Integer, List<Role>> selectRoleByUserIds(List<Integer> userIds) {
        Map<Integer, List<Role>> map = new HashMap<>();
        for (Integer userId : userIds) {
            map.putIfAbsent(userId, userRoleMapper.selectRolesByUserId(userId));
        }
        return map;
    }

    public List<Role> selectSingleUserRoles(Integer userId) {
        return selectRoleByUserIds(Collections.singletonList(userId)).get(userId);
    }

    public boolean addUser(UserInfoQuery userInfoQO) {
        // 验证用户账户唯一性
        if (isUserCodeExists(userInfoQO.getUserCode())) {
            return false;
        }
        UserInfo userInfo = createUserFromQO(userInfoQO);
        return save(userInfo);
    }

    private boolean isUserCodeExists(String userCode) {
        return this.lambdaQuery()
                .eq(UserInfo::getUserCode, userCode)
                .eq(UserInfo::getIsDelete, "0")
                .exists();
    }

    /**
     * 封装用户记录存在后的，合法性校验
     */
    public UserInfo getValidUserInfo(Integer userId) {
        return this.lambdaQuery()
                .eq(UserInfo::getUserId, userId)
                .eq(UserInfo::getIsDelete, "0")
                .eq(UserInfo::getUserState, Constants.USER_STATE_NOT_PASS)
                .one();
    }

    private UserInfo createUserFromQO(UserInfoQuery userInfoQO) {
        String encryptedPwd = passwordEncoder.encode(userInfoQO.getUserPwd());
        return new UserInfo()
                .setUserName(userInfoQO.getUserName())
                .setUserCode(userInfoQO.getUserCode())
                .setUserPwd(encryptedPwd)
                .setUserState(Constants.USER_STATE_NOT_PASS)
                .setUserType("3")
                .setIsDelete("0");
    }

    public boolean resetPassword(Integer userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        // 检查用户是否存在且可用
        UserInfo user = this.getValidUserInfo(userId);
        if (user == null) {
            return false;
        }
        // 重置密码
        String defaultPassword = "123456";
        String encryptedPassword = passwordEncoder.encode(defaultPassword);
        // 使用 UpdateWrapper 直接更新，避免先查询
        boolean success = update(
                new LambdaUpdateWrapper<UserInfo>()
                        .eq(UserInfo::getUserId, userId)
                        .eq(UserInfo::getIsDelete, "0") // 只更新未删除的用户
                        .eq(UserInfo::getUserState, USER_STATE_PASS) // 只更新启用状态的用户
                        .set(UserInfo::getUserPwd, encryptedPassword)
        );
        if (success) {
            log.info("用户 {} 密码重置成功：{}", user.getUserCode(), user.getUserPwd());
            // 这里可以添加发送通知的逻辑
        }
        return success;
    }
}