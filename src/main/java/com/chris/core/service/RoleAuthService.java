package com.chris.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.entity.Result;
import com.chris.core.entity.dto.RoleAuthAssignDTO;
import com.chris.core.entity.po.AuthInfo;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.RoleAuth;
import com.chris.core.exception.ServiceException;
import com.chris.core.mapper.RoleAuthMapper;
import com.chris.core.util.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.chris.core.constant.Constants.M_ROLE;

@Service
@Slf4j
public class RoleAuthService extends ServiceImpl<RoleAuthMapper, RoleAuth> {

    private final SysAuthService sysAuthService;
    private final SysRoleService sysRoleService;

    public RoleAuthService(SysAuthService sysAuthService, SysRoleService sysRoleService) {
        this.sysAuthService = sysAuthService;
        this.sysRoleService = sysRoleService;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean assignAuthsToRole(RoleAuthAssignDTO assignDTO) {
        Role role = sysRoleService.getValidRole(assignDTO.getRoleId());
        if (role == null) {
            throw new ServiceException(M_ROLE, 501, "角色已被禁用，无法分配权限", null);
        }
        validateAuthIds(assignDTO);

        // 3. 删除角色原有的权限关联
        this.remove(new LambdaQueryWrapper<RoleAuth>()
                .eq(RoleAuth::getRoleId, assignDTO.getRoleId()));

        // 4. 添加新的权限关联
        List<RoleAuth> roleAuths = assignDTO.getAuthIds().stream()
                .map(authId -> new RoleAuth()
                        .setRoleId(assignDTO.getRoleId())
                        .setAuthId(authId))
                .toList();

        boolean saveSuccess = SpringUtil.getAopProxy(this).saveBatch(roleAuths);
        log.info("角色 {} 的权限已更新，新权限ID: {}", role.getRoleName()
                , assignDTO.getAuthIds());
        return saveSuccess;
    }

    private void validateAuthIds(RoleAuthAssignDTO assignDTO) {
        if (assignDTO.getAuthIds() == null || assignDTO.getAuthIds().isEmpty()) {
            return; // 空权限列表可能是合法的
        }
        // 获取有效的权限列表
        List<AuthInfo> validAuths = sysAuthService.listByIds(assignDTO.getAuthIds());
        // 检查是否所有权限ID都存在
        if (validAuths.size() != assignDTO.getAuthIds().size()) {
            throw new ServiceException(M_ROLE, 501, "存在无效权限", null, assignDTO);
        }
        // 检查权限状态是否都是启用状态
        boolean hasAny = validAuths.stream()
                .anyMatch(auth -> !"1".equals(auth.getAuthState()));
        if (hasAny) {
            throw new ServiceException(M_ROLE, 501, "存在已禁用权限", null, assignDTO);
        }
    }

}
