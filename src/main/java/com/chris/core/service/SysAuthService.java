package com.chris.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.constant.Constants;
import com.chris.core.entity.Result;
import com.chris.core.entity.dto.AuthInfoDTO;
import com.chris.core.entity.po.AuthInfo;
import com.chris.core.entity.po.RoleAuth;
import com.chris.core.mapper.AuthInfoMapper;
import com.chris.core.mapper.RoleAuthMapper;
import com.chris.core.util.SpringUtil;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


/**
 * 权限信息服务实现
 */
@Service
public class SysAuthService extends ServiceImpl<AuthInfoMapper, AuthInfo> {

    @Resource
    private AuthInfoMapper authInfoMapper;
    
    @Resource
    private RoleAuthMapper roleAuthMapper;

    /**
     * 为前端返回权限信息树，用于为当前登录用户渲染菜单
     */
    @Cacheable(value = Constants.CACHE_USER_MENUS, key = "#userId")
    public List<AuthInfo> getTreeAuthInfoByUserId(Integer userId) {
        List<AuthInfo> foobar;
        if (userId == 1) {
            foobar = SpringUtil.getAopProxy(this).getAllAuthList().stream()
                    .filter(authInfo -> authInfo.getAuthState().equals("1"))
                    .toList();
        } else {
            foobar = authInfoMapper.selectAuthInfoByUserId(userId);
        }
        return buildAuthTree(foobar, 0);
    }

    public List<Integer> getAuthIdsFromUserTree(Integer userId) {
        // 按理来说会直接命中缓存
        List<AuthInfo> raw = SpringUtil.getAopProxy(this).getTreeAuthInfoByUserId(userId);
        List<Integer> authIds = new ArrayList<>();
        extractAuthIds(raw, authIds);
        return authIds;
    }

    /**
     * 递归提取权限树中的所有权限ID
     */
    private void extractAuthIds(List<AuthInfo> authInfoList, List<Integer> authIds) {
        if (authInfoList == null || authInfoList.isEmpty()) {
            return;
        }

        for (AuthInfo authInfo : authInfoList) {
            // 添加当前权限ID
            authIds.add(authInfo.getAuthId());

            // 递归处理子权限
            if (authInfo.getChildAuth() != null && !authInfo.getChildAuth().isEmpty()) {
                extractAuthIds(authInfo.getChildAuth(), authIds);
            }
        }
    }

    /**
     * 获取系统所有权限（完整的权限树）
     */
    @Cacheable(value = Constants.CACHE_SYS_AUTHS, key = "'all'")
    public List<AuthInfo> getSysTreeAuthInfo() {
        // 查询所有权限（包含已禁用的），按排序字段排序
        List<AuthInfo> allAuths = authInfoMapper.selectList(
                new LambdaQueryWrapper<AuthInfo>()
                        .orderByAsc(AuthInfo::getAuthOrder)
                        .orderByAsc(AuthInfo::getAuthId)
        );
        return buildAuthTree(allAuths, 0);
    }

    /**
     * 获取系统所有权限（平铺列表，不分树形）
     */
    @Cacheable(value = Constants.CACHE_SYS_AUTHS, key = "'list'")
    public List<AuthInfo> getAllAuthList() {
        return authInfoMapper.selectList(
                new LambdaQueryWrapper<AuthInfo>()
                        .orderByAsc(AuthInfo::getAuthOrder)
                        .orderByAsc(AuthInfo::getAuthId)
        );
    }

    /**
     * 获取用户的权限列表，根据权限类型筛选
     */
    @Cacheable(value = Constants.CACHE_USER_MENUS, key = "#userId + #authType")
    public List<AuthInfo> getUserAuthListByType(Integer userId, String authType) {
        List<AuthInfo> foobar;
        // 超级管理员后门
        if (userId == 1) {
            foobar = SpringUtil.getAopProxy(this).getAllAuthList();
        } else {
            foobar = authInfoMapper.selectAuthInfoByUserId(userId);
        }
        return foobar.stream()
                .filter(auth -> auth.getAuthType().equals(authType))
                .toList();
    }

    public Result<String> checkNameDuplicate(String authName, String successValue) {
        boolean exists = this.exists(new LambdaQueryWrapper<AuthInfo>()
                .eq(AuthInfo::getAuthName, authName));
        return exists ? Result.ok() : Result.ok(successValue);
    }

    public Result<String> checkUrlDuplicate(String authUrl, String successValue) {
        boolean exists = this.exists(new LambdaQueryWrapper<AuthInfo>()
                .eq(AuthInfo::getAuthUrl, authUrl));
        return exists ? Result.ok() : Result.ok(successValue);
    }

    public Result<String> checkCodeDuplicate(String authCode, String successValue) {
        boolean exists = this.exists(new LambdaQueryWrapper<AuthInfo>()
                .eq(AuthInfo::getAuthCode, authCode));
        return exists ? Result.ok() : Result.ok(successValue);
    }

    /**
     * 构建权限树，传递的是不分树型的权限列表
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

    public Result<String> addAuth(AuthInfoDTO dto) {
        Result<String> bar = checkNameDuplicate(dto.getAuthName(), "bar");
        Result<String> foo = checkUrlDuplicate(dto.getAuthUrl(), "foo");
        Result<String> baz = checkCodeDuplicate(dto.getAuthCode(), "baz");
        if ((bar.getData() + foo.getData() + baz.getData()).length() != 9) {
            return Result.fail(500, "权限字段重复");
        }
        boolean success = this.save(dto.toPo());
        if (success) {
            // 新增权限后清除缓存
            clearSystemAuthCache();
            return Result.ok();
        }
        return Result.fail(500, "权限添加失败");
    }

    public Result<String> updateAuth(AuthInfo authInfo) {
        boolean success = this.updateById(authInfo);
        if (success) {
            // 修改权限后清除所有相关缓存
            clearAuthCache();
            return Result.ok();
        }
        return Result.fail(500, "权限修改失败");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<String> deleteAuth(Integer authId) {
        // 检查是否有子权限
        /* boolean hasChildren = this.lambdaQuery()
                .eq(AuthInfo::getParentId, authId)
                .exists();
        if (hasChildren) {
            return Result.fail(500, "请先删除子权限");
        } */

        // 删除权限记录
        boolean success = this.removeById(authId);
        if (success) {
            // 删除角色-权限映射关系
            roleAuthMapper.delete(new LambdaQueryWrapper<RoleAuth>()
                    .eq(RoleAuth::getAuthId, authId));
            
            // 删除权限后清除所有相关缓存
            clearAuthCache();
            return Result.ok();
        }
        return Result.fail(500, "权限删除失败");
    }

    /**
     * 批量删除权限
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<String> deleteAuthBatch(List<Integer> authIds) {
        // 检查是否有子权限
        boolean hasChildren = this.lambdaQuery()
                .in(AuthInfo::getParentId, authIds)
                .exists();
        if (hasChildren) {
            return Result.fail(500, "选中的权限包含父权限，请先删除子权限");
        }

        // 删除权限记录
        boolean success = this.removeByIds(authIds);
        if (success) {
            // 删除角色-权限映射关系
            roleAuthMapper.delete(new LambdaQueryWrapper<RoleAuth>()
                    .in(RoleAuth::getAuthId, authIds));
            
            // 批量删除后清除缓存
            clearAuthCache();
            return Result.ok();
        }
        return Result.fail(500, "批量删除失败");
    }

    /**
     * 启用/禁用权限
     */
    public Result<String> updateAuthState(Integer authId, String authState) {
        SysAuthService that = SpringUtil.getAopProxy(this);
        // 查所有子权限
        List<AuthInfo> tree = buildAuthTree(that.getAllAuthList(), authId);
        List<Integer> children = new ArrayList<>();
        extractAuthIds(tree, children);
        children.add(authId);
        // 更新状态
        boolean success = this.lambdaUpdate()
                .set(AuthInfo::getAuthState, authState)
                .in(AuthInfo::getAuthId, children)
                .update();
        if (success) {
            // 状态变更后清除缓存
            clearAuthCache();
            return Result.ok();
        }
        return Result.fail(500, "权限状态更新失败");
    }

    /**
     * 清除所有权限相关缓存
     * 在权限数据发生变更时调用
     */
    public void clearAuthCache() {
        clearAllUserMenuCache();
        clearSystemAuthCache();
    }

    /**
     * 清除指定用户的菜单缓存
     */
    public void clearUserMenuCache(Integer userId, String authType) {
        SpringUtil.clearCacheByKey(Constants.CACHE_USER_MENUS, userId);
        SpringUtil.clearCacheByKey(Constants.CACHE_USER_MENUS, userId + authType);
    }

    /**
     * 清除所有用户的菜单缓存
     */
    public void clearAllUserMenuCache() {
        SpringUtil.clearCacheByName(Constants.CACHE_USER_MENUS);
    }

    /**
     * 清除系统权限缓存
     */
    public void clearSystemAuthCache() {
        SpringUtil.clearCacheByName(Constants.CACHE_SYS_AUTHS);
    }
}