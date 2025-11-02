package com.chris.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.ProductType;
import com.chris.service.ProductTypeService;
import com.chris.mapper.ProductTypeMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【product_type(商品分类表)】的数据库操作Service实现
* @createDate 2025-08-27 09:31:06
*/
@Service
public class ProductTypeServiceImpl extends ServiceImpl<ProductTypeMapper, ProductType>
    implements ProductTypeService{

}




