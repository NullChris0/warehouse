package com.chris.core.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.RoleAuth;
import com.chris.core.mapper.RoleAuthMapper;
import com.chris.core.mapper.RoleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysRoleService extends ServiceImpl<RoleMapper, Role> {
    private final RoleAuthMapper roleAuthMapper;

    public SysRoleService(RoleAuthMapper roleAuthMapper) {
        this.roleAuthMapper = roleAuthMapper;
    }

    public List<Integer> getAuthIdsForRole(Integer roleId) {
        return roleAuthMapper.selectAuthIdByRoleId(roleId).stream()
                .map(RoleAuth::getAuthId)
                .toList();
    }

    /**
     * 封装角色记录存在后的，合法性校验
     */
    public Role getValidRole(Integer roleId) {
        return this.lambdaQuery()
                .eq(Role::getRoleId, roleId)
                .eq(Role::getRoleState, "1")
                .one();
    }

    /**
     * 分页查询角色列表（关联创建人信息）
     */
    public IPage<Role> pageWithCreateUser(IPage<Role> page, Wrapper<Role> wrapper) {
        return baseMapper.selectDefaultPage(page, wrapper);
    }

}
