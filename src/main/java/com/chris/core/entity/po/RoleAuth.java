package com.chris.core.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName role_auth
 */
@TableName(value ="role_auth")
@Data
@Accessors(chain = true)
public class RoleAuth {
    @TableId(type = IdType.AUTO)
    private Integer roleAuthId;

    private Integer roleId;

    private Integer authId;
}