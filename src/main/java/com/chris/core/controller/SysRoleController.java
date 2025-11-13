package com.chris.core.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.core.entity.dto.RoleAuthAssignDTO;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.RoleAuth;
import com.chris.core.service.RoleAuthService;
import com.chris.core.service.SysAuthService;
import com.chris.core.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "角色模块")
@RestController
@RequestMapping("role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;
    private final RoleAuthService roleAuthService;
    private final SysAuthService sysAuthService;

    @Operation(summary = "分配用户角色的全部角色信息")
    @GetMapping("role-list")
    public Result<List<Role>> getRoleList() {
        return Result.ok(sysRoleService.lambdaQuery().eq(Role::getRoleState, "1").list());
    }

    @Operation(summary = "角色列表展示")
    @PreAuthorize("hasAuthority('role-findRole')")
    @GetMapping("role-page-list")
    public Result<IPage<Role>> getRoleListByUserId(Role query) {
        IPage<Role> page = PageDomain.buildFromRequest().toPage();
        // 使用 Wrappers.lambdaQuery() 创建查询条件
        LambdaQueryWrapper<Role> wrapper = Wrappers.<Role>lambdaQuery()
                .like(ObjectUtil.isNotEmpty(query.getRoleName()),
                        Role::getRoleName, query.getRoleName())
                .like(ObjectUtil.isNotEmpty(query.getRoleCode()),
                        Role::getRoleCode, query.getRoleCode())
                .eq(ObjectUtil.isNotEmpty(query.getRoleState()),
                        Role::getRoleState, query.getRoleState());
        return Result.ok(sysRoleService.pageWithCreateUser(page, wrapper));
    }

    @Operation(summary = "角色新增")
    @PreAuthorize("hasAuthority('role-addRole')")
    @PostMapping("role-add")
    public Result<Boolean> addRole(@RequestBody @Valid Role role) {
        return Result.ok(sysRoleService.save(role));
    }

    @Operation(summary = "角色修改")
    @PreAuthorize("hasAuthority('role-updateRole')")
    @PutMapping("role-update")
    public Result<Boolean> updateRole(@RequestBody @Valid Role role) {
        return Result.ok(sysRoleService.updateById(role));
    }

    @Operation(summary = "角色删除")
    @PreAuthorize("hasAuthority('role-deleteRole')")
    @DeleteMapping("role-delete/{id}")
    public Result<Boolean> deleteRole(@PathVariable Integer id) {
        return Result.ok(roleAuthService.deleteRoleCascade(id));
    }

    @Operation(summary = "角色状态修改")
    @PreAuthorize("hasAuthority('role-updateState')")
    @PutMapping("role-state-update")
    public Result<Boolean> changeRoleState(@RequestBody Map<String, Object> map) {
        Role role = new Role();
        BeanUtil.copyProperties(map, role);
        sysAuthService.clearAllUserMenuCache();
        return Result.ok(sysRoleService.updateById(role));
    }

    @Operation(summary = "角色权限树回显")
    @GetMapping("role-auth")
    public Result<List<Integer>> getRoleAuth(Integer roleId) {
//        return Result.ok(sysRoleService.getAuthIdsForRole(roleId));
        return Result.ok(roleAuthService.listObjs(
                Wrappers.<RoleAuth>lambdaQuery()
                        .select(RoleAuth::getAuthId)
                        .eq(RoleAuth::getRoleId, roleId)
                , obj -> ((Number) obj).intValue()
        ));
    }

    @Operation(summary = "角色授权")
    @PreAuthorize("hasAuthority('role-updateAuth')")
    @PutMapping("auth-grant")
    public Result<Boolean> assignAuths(@RequestBody @Valid RoleAuthAssignDTO assignDTO) {
        boolean res = roleAuthService.assignAuthsToRole(assignDTO);
        return Result.ok(res);
    }
}
