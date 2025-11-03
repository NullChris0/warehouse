package com.chris.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.entity.po.AuthInfo;
import com.chris.core.entity.vo.LoginUser;
import com.chris.core.entity.qo.LoginUserQuery;
import com.chris.core.enums.ResultCode;
import com.chris.core.exception.ServiceException;
import com.chris.core.mapper.AuthInfoMapper;
import com.chris.core.security.AuthenticationContextHolder;
import com.chris.core.util.RedisCache;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.chris.core.constant.Constants.*;

/**
 * 权限信息服务实现
 */
@Service
public class SysAuthService extends ServiceImpl<AuthInfoMapper, AuthInfo> {

    @Resource
    private AuthInfoMapper authInfoMapper;

    /**
     * 为前端返回权限信息树，用于为当前登录用户渲染菜单
     */
    @Cacheable(value = "userMenus", key = "#userId")
    public List<AuthInfo> getTreeAuthInfoByUserId(Integer userId) {
        return buildAuthTree(authInfoMapper.selectAuthInfoByUserId(userId), 0);
    }

    /**
     * 获取系统所有权限（完整的权限树）
     */
    @Cacheable(value = "sysAuths", key = "'all'")
    public List<AuthInfo> getSysTreeAuthInfo() {
        // 查询所有未删除的权限，按排序字段排序
        List<AuthInfo> allAuths = authInfoMapper.selectList(
                new LambdaQueryWrapper<AuthInfo>()
                        .eq(AuthInfo::getAuthState, "1") // 只查询未删除的权限
                        .orderByAsc(AuthInfo::getAuthOrder)
                        .orderByAsc(AuthInfo::getAuthId)
        );
        return buildAuthTree(allAuths, 0);
    }

    /**
     * 获取系统所有权限（平铺列表，不分树形）
     */
    @Cacheable(value = "sysAuths", key = "'list'")
    public List<AuthInfo> getAllAuthList() {
        return authInfoMapper.selectList(
                new LambdaQueryWrapper<AuthInfo>()
                        .eq(AuthInfo::getAuthState, "1")
                        .orderByAsc(AuthInfo::getAuthOrder)
                        .orderByAsc(AuthInfo::getAuthId)
        );
    }

    /**
     * 根据权限类型获取权限树
     */
    @Cacheable(value = "sysAuths", key = "#authType")
    public List<AuthInfo> getAuthTreeByType(String authType) {
        List<AuthInfo> auths = authInfoMapper.selectList(
                new LambdaQueryWrapper<AuthInfo>()
                        .eq(AuthInfo::getAuthState, "1")
                        .eq(AuthInfo::getAuthType, authType) // 按权限类型筛选
                        .orderByAsc(AuthInfo::getAuthOrder)
                        .orderByAsc(AuthInfo::getAuthId)
        );
        return buildAuthTree(auths, 0);
    }

    /**
     * 构建权限树
     */
    private List<AuthInfo> buildAuthTree(List<AuthInfo> authInfoList, Integer parentId) {
        List<AuthInfo> firstLevel = new ArrayList<>();
        for (AuthInfo authInfo : authInfoList) {
            if (parentId.equals(authInfo.getParentId())) {
                firstLevel.add(authInfo);
            }
        }
        for (AuthInfo authInfo : firstLevel) {
            authInfo.setChildAuth(buildAuthTree(authInfoList, authInfo.getAuthId()));
        }
        return firstLevel;
    }
}