package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName unit
 */
@TableName(value ="unit")
@Data
@Accessors(chain = true)
public class Unit {
    @TableId(type = IdType.AUTO)
    private Integer unitId;

    private String unitName;

    private String unitDesc;
}