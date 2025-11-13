package com.chris.entity.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

// 商品详情VO
@Data
public class ProductDTO {
    private Integer productId;
    private String imgs;
    private String productName;
    private String brandName;
    private String typeName;
    private String supplyName;
    private String placeName;
    private String storeName;
    private Integer productInvent;
    private String upDownState;
    private BigDecimal salePrice;
    private String unitName;
    private LocalDate productDate;
    private LocalDate suppDate;
    private BigDecimal inPrice;
    private String productNum;

    @TableField(exist = false)
    private String isOverDate;  // 与前端配合

    @TableField(exist = false)
    private Integer storeId;
}
