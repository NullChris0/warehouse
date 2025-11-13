package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.*;


import com.chris.core.entity.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName transshipment
 */
@TableName(value ="transshipment")
@Data
@Accessors(chain = true)
public class Transshipment extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Integer transId;

    private Integer targetStoreId;

    private Integer sourceStoreId;

    private Integer targetProductId;

    private Integer sourceProductId;

    private Integer transNum;

    private String auditState;
}