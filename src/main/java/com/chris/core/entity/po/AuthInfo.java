package com.chris.core.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import java.util.List;

import com.chris.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @TableName auth_info
 */
@TableName(value ="auth_info")
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class AuthInfo extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Integer authId;

    private Integer parentId;

    private String authName;

    private String authDesc;

    private Integer authGrade;

    private String authType;

    private String authUrl;

    private String authCode;

    private Integer authOrder;

    private String authState;

    // 额外的属性，保存子权限(菜单)的集合
    @TableField(exist = false)
    private List<AuthInfo> childAuth;
}