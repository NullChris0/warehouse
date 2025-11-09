package com.chris.service;

import com.chris.entity.po.ProductType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author qiaoy
* @description 针对表【product_type(商品分类表)】的数据库操作Service
* @createDate 2025-08-27 09:31:06
*/
public interface ProductTypeService extends IService<ProductType> {

    /**
     * 构建树状查询结果
     */
    List<ProductType> treeList();
}
