package com.chris.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @TableName place
 */
@TableName(value ="place")
@Data
@Accessors(chain = true)
public class Place {
    @TableId(type = IdType.AUTO)
    private Integer placeId;

    private String placeName;

    private String placeNum;

    private String introduce;

    private String isDelete;
}