package com.chris.core.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.core.entity.dto.RoleAuthAssignDTO;
import com.chris.core.entity.po.Role;
import com.chris.core.service.RoleAuthService;
import com.chris.core.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

    @Operation(summary = "分配用户角色的全部角色信息")
    @GetMapping("role-list")
    public Result<List<Role>> getRoleList() {
        return Result.ok(sysRoleService.list());
    }

    @Operation(summary = "角色列表展示")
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
                        Role::getRoleState, query.getRoleState())
                .orderByDesc(Role::getCreateTime);
        return Result.ok(sysRoleService.page(page, wrapper));
    }

    @Operation(summary = "角色权限树回显")
    @GetMapping("role-auth")
    public Result<List<Integer>> getRoleAuth(Integer roleId) {
        return Result.ok(sysRoleService.getAuthIdsForRole(roleId));
    }

    @Operation(summary = "角色授权")
    @PutMapping("auth-grant")
    public Result<Boolean> assignAuths(@RequestBody @Valid RoleAuthAssignDTO assignDTO) {
        boolean res = roleAuthService.assignAuthsToRole(assignDTO);
        return Result.ok(res);
    }
}
