package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.*;

import java.math.BigDecimal;
import java.util.Date;

import com.chris.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @TableName product
 */
@TableName(value ="product")
@EqualsAndHashCode(callSuper = false)
@Data
@Accessors(chain = true)
public class Product extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Integer productId;

    private Integer storeId;

    private Integer brandId;

    private String productName;

    private String productNum;

    private Integer productInvent;

    private Integer typeId;

    private Integer supplyId;

    private Integer placeId;

    private Integer unitId;

    private String introduce;

    private String upDownState;

    private BigDecimal inPrice;

    private BigDecimal salePrice;

    private BigDecimal memPrice;

    private String imgs;

    private Date productDate;

    private Date suppDate;
}