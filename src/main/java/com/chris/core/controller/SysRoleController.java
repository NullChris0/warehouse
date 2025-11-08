package com.chris.core.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.core.entity.po.Role;
import com.chris.core.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "角色模块")
@RestController
@RequestMapping("role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "分配用户角色的全部角色信息")
    @GetMapping("role-list")
    public Result<List<Role>> getRoleList() {
        return Result.ok(sysRoleService.list());
    }

    @Operation(summary = "角色列表展示")
    @GetMapping("role-page-list")
    public Result<IPage<Role>> getRoleListByUserId(Role query) {
        IPage<Role> page = PageDomain.buildFromRequest().toPage();
        Map<String, Object> eqS = BeanUtil.beanToMap(query);
        QueryWrapper<Role> wrapper = new QueryWrapper<>();
        wrapper.allEq(true, eqS, false);
        return Result.ok(sysRoleService.getBaseMapper().selectDefaultPage(page, wrapper));
    }

    @Operation(summary = "角色权限树回显")
    @GetMapping("role-auth")
    public Result<List<Integer>> getRoleAuth(Integer roleId) {
        return Result.ok(sysRoleService.getAuthIdsForRole(roleId));
    }
}
