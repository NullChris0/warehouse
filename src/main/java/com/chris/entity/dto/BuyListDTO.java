package com.chris.entity.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BuyListDTO {
    private Integer buyId;
    private String storeName;
    private String productName;
    private Integer buyNum;
    private Integer factBuyNum;
    private String buyUser;
    private LocalDateTime buyTime;
    private String phone;
    private Integer isIn;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startTime;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endTime;

    private Integer storeId;

    // 计算属性：用于与数据库 DATETIME 比较
    @JsonIgnore
    public LocalDateTime getStartDateTime() {
        return startTime == null ? null : startTime.atStartOfDay();
    }

    // 采用左闭右开区间，endTime 当天全部包含
    @JsonIgnore
    public LocalDateTime getEndExclusiveDateTime() {
        return endTime == null ? null : endTime.plusDays(1).atStartOfDay();
    }
}
