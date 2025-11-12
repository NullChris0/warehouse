package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName transshipment
 */
@TableName(value ="transshipment")
@Data
public class Transshipment {
    @TableId(type = IdType.AUTO)
    private Integer transId;

    private Integer targetStoreId;

    private Integer sourceStoreId;

    private Integer targetProductId;

    private Integer sourceProductId;

    private Integer transNum;

    private String auditState;

    private Integer createBy;

    private Date createTime;
}