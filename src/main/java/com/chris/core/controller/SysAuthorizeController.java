package com.chris.core.controller;

import com.chris.core.entity.Result;
import com.chris.core.entity.dto.AuthInfoDTO;
import com.chris.core.entity.po.AuthInfo;
import com.chris.core.entity.vo.AuthInfoVO;
import com.chris.core.service.SysAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "授权接口")
@RestController
@RequestMapping("/auth")
public class SysAuthorizeController {

    private final SysAuthService sysAuthService;

    public SysAuthorizeController(SysAuthService sysAuthService) {
        this.sysAuthService = sysAuthService;
    }

    @Operation(summary = "权限界面展示")
    @GetMapping("auth-tree")
    public Result<List<AuthInfoVO>> authTree() {
        List<AuthInfoVO> res = sysAuthService.getSysTreeAuthInfo().stream()
                .map(AuthInfoVO::fromPO)
                .toList();
        return Result.ok(res);
    }

    @Operation(summary = "新增权限，name, code, url不能重复")
    @PostMapping("auth-add")
    public Result<String> authAdd(@RequestBody AuthInfoDTO dto) {
        return sysAuthService.addAuth(dto);
    }

    @Operation(summary = "删除权限")
    @DeleteMapping("auth-delete/{authId}")
    public Result<String> authDelete(@PathVariable("authId") Integer authId) {
        return sysAuthService.deleteAuth(authId);
    }

    @Operation(summary = "修改权限")
    @PutMapping("auth-update")
    public Result<String> authUpdate(@RequestBody AuthInfo info) {
        return sysAuthService.updateAuth(info);
    }

    @Operation(summary = "禁用权限")
    @PutMapping("auth-disable/{authId}")
    public Result<String> authDisable(@PathVariable("authId") Integer authId) {
        return sysAuthService.updateAuthState(authId, "0");
    }

    @Operation(summary = "启用权限")
    @PutMapping("auth-enable/{authId}")
    public Result<String> authEnable(@PathVariable("authId") Integer authId) {
        return sysAuthService.updateAuthState(authId, "1");
    }


    @Operation(summary = "新增权限时重名检查的回显（模块级权限）")
    @GetMapping("name-check")
    public Result<String> nameCheck(String authName) {
        return sysAuthService.checkNameDuplicate(authName, "bar");
    }

    @Operation(summary = "新增权限时重复url检查（列表级权限）")
    @GetMapping("url-check")
    public Result<String> urlCheck(String authUrl) {
        return sysAuthService.checkUrlDuplicate(authUrl, "foo");
    }

    @Operation(summary = "新增权限时重复code检查（按钮级权限）")
    @GetMapping("code-check")
    public Result<String> codeCheck(String authCode) {
        return sysAuthService.checkCodeDuplicate(authCode, "foobar");
    }

    @Operation(summary = "清除权限缓存")
    @PostMapping("clear-cache")
    public Result<String> clearAuthCache() {
        sysAuthService.clearAuthCache();
        return Result.ok();
    }

    @Operation(summary = "清除用户菜单缓存")
    @PostMapping("clear-user-cache/{userId}")
    public Result<String> clearUserMenuCache(@PathVariable Integer userId) {
        sysAuthService.clearUserMenuCache(userId, "3");
        return Result.ok();
    }

}
