package com.chris.core.controller;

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

@Tag(name = "角色模块")
@RestController
@RequestMapping("role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "角色列表")
    @GetMapping("role-list")
    public Result<List<Role>> getRoleList() {
        return Result.ok(sysRoleService.list());
    }

}
