package com.chris.core.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.Result;
import com.chris.core.entity.dto.UserRoleAssignDTO;
import com.chris.core.entity.po.Role;
import com.chris.core.entity.po.UserInfo;
import com.chris.core.entity.qo.UserInfoQuery;
import com.chris.core.entity.vo.AuthInfoVO;
import com.chris.core.enums.ResultCode;
import com.chris.core.exception.ServiceException;
import com.chris.core.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static com.chris.core.constant.Constants.M_USER;


@Tag(name = "用户模块")
@RestController
@RequestMapping("user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysAuthService sysAuthService;
    private final SysUserService sysUserService;
    private final UserRoleService userRoleService;

    @Operation(summary = "用户权限数据，返回的是菜单树")
    @GetMapping("auth-list")
    public Result<List<AuthInfoVO>> getAuthList() {
        Integer userId = TokenService.getLoginUser().getUserId();
        return Optional.ofNullable(userId)
                .map(sysAuthService::getTreeAuthInfoByUserId)
                .map(authInfos -> authInfos.stream()
                        .map(AuthInfoVO::fromPO)
                        .toList())
                .map(Result::ok)
                .orElse(Result.fail(ResultCode.SERVICE_ERROR));
    }

    @Operation(summary = "用户列表")
    @PreAuthorize("hasAuthority('user-findUser')")
    @GetMapping("user-list")
    public Result<IPage<UserInfo>> getUserList(UserInfo query, HttpServletRequest request) {
        Boolean isExport = (Boolean) request.getAttribute("IS_EXPORT");
        IPage<UserInfo> result = sysUserService.selectUserInfoPage(query, isExport);
        return Result.ok(result);
    }

    @Operation(summary = "某个用户的角色")
    @GetMapping("user-role-list/{userId}")
    public Result<List<Role>> getUserRoleList(@PathVariable Integer userId) {
        return Result.ok(sysUserService.selectSingleUserRoles(userId));
    }

    @Operation(summary = "用户列表导出数据")
    @GetMapping("exportTable")
    public void exportTable(HttpServletResponse response, HttpServletRequest request) {
        RequestDispatcher dispatcher = request.getRequestDispatcher("user-list");
        try {
            request.setAttribute("IS_EXPORT", true);
            dispatcher.forward(request, response);  // 请求转发，复用
        } catch (ServletException | IOException e) {
            throw new ServiceException(M_USER, ResultCode.SYS_ERROR, e);
        }
        // 不会导致响应体嵌套数据，如{data:{data{}}, msg:"", code:200}
    }

    @Operation(summary = "更新用户基本信息")
    @PreAuthorize("hasAuthority('user-updateUser')")
    @PutMapping("updateUser")
    public Result<String> updateUser(@RequestBody UserInfoQuery query) {
        return Optional.ofNullable(query)
                .map(UserInfoQuery::getUserId)
                .map(sysUserService::getById)
                .map(user -> {
                    Optional.ofNullable(query.getUserName()).ifPresent(user::setUserName);
                    Optional.ofNullable(query.getUserState()).ifPresent(user::setUserState);
                    Optional.ofNullable(query.getUserState()).ifPresent(user::setUserState);
                    return user;
                })
                .map(sysUserService::updateById)
                .map(res -> res ? Result.<String>ok() : Result.<String>fail(ResultCode.SYS_ERROR))
                .orElse(Result.fail(ResultCode.SYS_ERROR));
    }

    @Operation(summary = "更新用户状态")
    @PreAuthorize("hasAuthority('user-updateState')")
    @PutMapping("updateState")
    public void updateState(HttpServletResponse response, HttpServletRequest request) {
        RequestDispatcher dispatcher = request.getRequestDispatcher("updateUser");
        try {
            dispatcher.forward(request, response);  // 请求转发，复用
        } catch (ServletException | IOException e) {
            throw new ServiceException(M_USER, ResultCode.SYS_ERROR, e);
        }
    }

    @Operation(summary = "删除某个用户")
    @PreAuthorize("hasAuthority('user-deleteUser')")
    @DeleteMapping("deleteUser/{userId}")
    public Result<String> deleteUser(@PathVariable Integer userId) {
        return Optional.ofNullable(userId)
                .map(sysUserService.getBaseMapper()::deleteById)
                .map(res -> res > 0 ? Result.<String>ok() : Result.<String>fail(ResultCode.SYS_ERROR))
                .orElse(Result.fail(ResultCode.SYS_ERROR));
    }

    @Operation(summary = "新增用户")
    @PreAuthorize("hasAuthority('user-addUser')")
    @PostMapping("addUser")
    public Result<String> addUser(@RequestBody UserInfoQuery query) {
        return sysUserService.addUser(query) ? Result.ok("用户添加成功") : Result.fail(ResultCode.SYS_ERROR);
    }

    @Operation(summary = "重置密码")
    @PreAuthorize("hasAuthority('user-resetPwd')")
    @PutMapping("updatePwd/{userId}")
    public Result<String> updatePwd(@PathVariable Integer userId) {
        return sysUserService.resetPassword(userId) ? Result.ok() : Result.fail(ResultCode.SYS_ERROR);
    }

    @Operation(summary = "分配角色")
    @PreAuthorize("hasAuthority('user-assignRole')")
    @PutMapping("assignRole")
    public Result<Boolean> assignRole(@RequestBody @Valid UserRoleAssignDTO roleData) {
        boolean res = userRoleService.assignRolesToUser(roleData);
        return Result.ok(res);
    }

    /**
     * 其实是在系统权限树的基础上筛选用户权限树，回显id列表
     */
    @Operation(summary = "用户权限（用户权限树回显）")
    @GetMapping("user-auth")
    public Result<List<Integer>> getUserAuth(Integer userId) {
        return Result.ok(sysAuthService.getAuthIdsFromUserTree(userId));
    }

    @Operation(summary = "用户批量删除")
    @DeleteMapping("deleteUserList")
    public Result<Boolean> deleteUserList(@RequestBody List<Integer> ids) {
        return Result.ok(sysUserService.removeByIds(ids));
    }
}
