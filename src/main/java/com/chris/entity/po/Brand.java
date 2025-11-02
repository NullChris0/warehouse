package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName brand
 */
@TableName(value ="brand")
@Data
@Accessors(chain = true)
public class Brand {
    @TableId(type = IdType.AUTO)
    private Integer brandId;

    private String brandName;

    private String brandLeter;

    private String brandDesc;
}