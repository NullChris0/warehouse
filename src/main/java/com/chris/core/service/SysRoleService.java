package com.chris.core.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.entity.po.Role;
import com.chris.core.mapper.RoleMapper;
import org.springframework.stereotype.Service;

@Service
public class SysRoleService extends ServiceImpl<RoleMapper, Role> {
}
