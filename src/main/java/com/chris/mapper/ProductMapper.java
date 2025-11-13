package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.dto.StoreInventoryDTO;
import com.chris.entity.po.Product;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chris.entity.dto.ProductDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
* @author qiaoy
* @description 针对表【product(商品表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:03
* @Entity com.chris.entity.po.Product
*/
public interface ProductMapper extends BaseMapper<Product> {

    IPage<ProductDTO> defaultPageList(IPage<ProductDTO> page, @Param("q")ProductDTO query);

    @Select("SELECT s.store_name as storeName, SUM(p.product_invent) as totalInvent FROM Product p JOIN store s ON p.store_id = s.store_id GROUP BY s.store_name")
    List<StoreInventoryDTO> findStoreInventory();

    // ProductMapper.java
    @Update("UPDATE product SET product_invent = product_invent - #{num} " +
            "WHERE store_id = #{storeId} AND product_id = #{productId}")
    int reduceInventory(@Param("storeId") Integer storeId, @Param("productId") Integer productId, @Param("num") Integer num);

}




