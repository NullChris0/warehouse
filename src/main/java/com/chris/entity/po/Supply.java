package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName supply
 */
@TableName(value ="supply")
@Data
@Accessors(chain = true)
public class Supply {
    @TableId(type = IdType.AUTO)
    private Integer supplyId;

    private String supplyNum;

    private String supplyName;

    private String supplyIntroduce;

    private String concat;

    private String phone;

    private String address;

    private String isDelete;
}