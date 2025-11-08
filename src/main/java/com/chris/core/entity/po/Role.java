package com.chris.core.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName role
 */
@TableName(value = "role")
@Data
@Accessors(chain = true)
public class Role {
    @TableId(type = IdType.AUTO)
    private Integer roleId;

    @NotEmpty
    private String roleName;

    private String roleDesc;

    @NotEmpty
    private String roleCode;

    private String roleState;

    private Integer createBy;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createTime;

    private Integer updateBy;

    private Date updateTime;

    @TableField(exist = false)
    private String createName;
}