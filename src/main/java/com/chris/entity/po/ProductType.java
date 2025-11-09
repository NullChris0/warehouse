package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @TableName product_type
 */
@TableName(value ="product_type")
@Data
@Accessors(chain = true)
public class ProductType {
    @TableId(type = IdType.AUTO)
    private Integer typeId;

    private Integer parentId;

    private String typeCode;

    private String typeName;

    private String typeDesc;

    @TableField(exist = false)
    private List<ProductType> children;
}