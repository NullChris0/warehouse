package com.chris.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.dto.StoreInventoryDTO;
import com.chris.entity.po.Product;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chris.entity.dto.ProductDTO;

import java.util.List;

/**
* @author qiaoy
* @description 针对表【product(商品表)】的数据库操作Service
* @createDate 2025-08-27 09:31:03
*/
public interface ProductService extends IService<Product> {

    IPage<ProductDTO> defaultPageList(IPage<ProductDTO> page, ProductDTO query);

    List<StoreInventoryDTO> findStoreInventory();
}
