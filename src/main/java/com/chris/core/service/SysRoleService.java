package com.chris.core.service;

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
}
