package com.chris.entity.dto;

import lombok.Data;

@Data
public class TransferAddDTO {
    private String productName;       // 源商品名称
    private String targetProductNum;  // 目标商品编号
    private Integer productInvent;    // 源商品库存（展示用）
    private Integer transNum;         // 调货数量
    private Integer sourceStoreId;    // 源仓库ID
    private Integer sourceProductId;  // 源商品ID
    private Integer targetStoreId;    // 目标仓库ID
}
