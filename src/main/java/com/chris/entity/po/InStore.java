package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName in_store
 */
@TableName(value ="in_store")
@Data
@Accessors(chain = true)
public class InStore {
    @TableId(type = IdType.AUTO)
    private Integer insId;

    private Integer storeId;

    private Integer productId;

    private Integer inNum;

    private Integer createBy;

    private Date createTime;

    private String isIn;
}