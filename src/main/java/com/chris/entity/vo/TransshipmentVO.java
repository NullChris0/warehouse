package com.chris.entity.vo;

import com.chris.core.entity.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
public class TransshipmentVO extends BaseEntity {
    private Integer transId;
    private String targetStoreName;
    private String targetProductName;
    private String sourceStoreName;
    private String sourceProductName;
    private Integer transNum;
    private String auditState;
    private String createName; // 操作人姓名
    private LocalDateTime createTime;
}