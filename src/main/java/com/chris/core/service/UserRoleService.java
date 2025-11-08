package com.chris.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.constant.Constants;
import com.chris.core.entity.dto.UserRoleAssignDTO;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.UserInfo;
import com.chris.core.entity.po.UserRole;
import com.chris.core.enums.ResultCode;
import com.chris.core.exception.ServiceException;
import com.chris.core.mapper.UserRoleMapper;
import com.chris.core.util.SpringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleService extends ServiceImpl<UserRoleMapper, UserRole> {

    private final SysUserService sysUserService;

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public boolean assignRolesToUser(UserRoleAssignDTO assignDTO) {
        UserInfo user = sysUserService.getById(assignDTO.getUserId());
        if (user == null || "1".equals(user.getIsDelete())) {
            throw new ServiceException(Constants.M_ROLE, ResultCode.SERVICE_ERROR, null);
        }
        if (Constants.USER_STATE_NOT_PASS.equals(user.getUserState())) {
            throw new ServiceException(Constants.M_ROLE, ResultCode.SERVICE_ERROR, null);
        }
        // 直接使用 DTO 中，前端提供的可选择列表（在 DTO 中由计算属性得到状态为1的角色映射）
        // 4. 删除用户原有的角色关联
        this.remove(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, assignDTO.getUserId()));

        // 5. 添加新的角色关联
        List<UserRole> userRoles = assignDTO.getRoleIdList().stream()
                .map(roleId -> new UserRole()
                        .setUserId(assignDTO.getUserId())
                        .setRoleId(roleId))
                .toList();

        boolean saveSuccess = SpringUtil.getAopProxy(this).saveBatch(userRoles);
        log.info("用户 {} 的角色已更新，新角色: {}", user.getUserCode()
                , assignDTO.getRoleList().stream().map(Role::getRoleName).toList());
        return saveSuccess;
    }
}
