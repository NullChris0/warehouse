package com.chris.core.controller;

import com.chris.core.entity.Result;
import com.chris.core.entity.vo.AuthInfoVO;
import com.chris.core.service.SysAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "通用接口")
@RestController
@RequestMapping("/common")
public class CommonController {

    @Autowired
    private SysAuthService authService;

    @Operation(summary = "权限界面展示")
    @GetMapping("auth-tree")
    public Result<List<AuthInfoVO>> authTree() {
        List<AuthInfoVO> res = authService.getSysTreeAuthInfo().stream()
                .map(AuthInfoVO::fromPO)
                .toList();
        return Result.ok(res);
    }
}
