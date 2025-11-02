package com.chris.core.entity.qo;

import com.chris.core.entity.vo.LoginUser;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 前端 QO 实体，用户登录表单。
 * @see LoginUser
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserQuery {

    @Schema(description = "用户账号")
    @NotBlank(message = "用户账号不能为空")
    private String userCode;

    @NotBlank(message = "密码不能为空")
    private String userPwd;

    private String userName;

    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    private String verificationCode;
}