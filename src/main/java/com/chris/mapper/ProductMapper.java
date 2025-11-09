package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.po.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chris.entity.dto.ProductDTO;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【product(商品表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:03
* @Entity com.chris.entity.po.Product
*/
public interface ProductMapper extends BaseMapper<Product> {

    IPage<ProductDTO> defaultPageList(IPage<ProductDTO> page, @Param("q")ProductDTO query);
}




