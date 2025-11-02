package com.chris.core.entity.po;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import com.chris.core.entity.vo.LoginUser;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 用户表数据实体。
 * @see LoginUser
 */
@TableName(value ="user_info")
@Data
@Accessors(chain = true)
public class UserInfo {
    @TableId(type = IdType.AUTO)
    private Integer userId;

    @Schema(description = "其实是用户登录的账号, 也是用户的唯一标识")
    private String userCode;

    private String userName;

    @JSONField(serialize = false)
    private String userPwd;

    @Schema(description = "用户类型, 1: 超级管理员, 2: 管理员, 3: 普通用户")
    private String userType;

    @Schema(description = "用户状态, 0: 未审核, 1: 已审核", allowableValues = {"0", "1"})
    private String userState;

    @TableLogic
    @Schema(description = "逻辑删除, 0: 未删除, 1: 已删除", allowableValues = {"0", "1"})
    private String isDelete;

    @TableField(fill = FieldFill.INSERT)
    private Integer createBy;

    @TableField(exist = false)
    private String createName;  // VO 中才显示

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Integer updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private List<Role> roles;
}