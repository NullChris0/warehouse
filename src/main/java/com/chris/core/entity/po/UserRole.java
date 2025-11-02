package com.chris.core.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName user_role
 */
@TableName(value ="user_role")
@Data
@Accessors(chain = true)
public class UserRole {
    @TableId(type = IdType.AUTO)
    private Integer userRoleId;

    private Integer roleId;

    private Integer userId;
}