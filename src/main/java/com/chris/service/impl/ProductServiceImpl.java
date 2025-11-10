package com.chris.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.entity.dto.StoreInventoryDTO;
import com.chris.entity.po.Product;
import com.chris.entity.dto.ProductDTO;
import com.chris.service.ProductService;
import com.chris.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author qiaoy
* @description 针对表【product(商品表)】的数据库操作Service实现
* @createDate 2025-08-27 09:31:03
*/
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product>
    implements ProductService{

    @Override
    public IPage<ProductDTO> defaultPageList(IPage<ProductDTO> page, ProductDTO query) {
        return baseMapper.defaultPageList(page, query);
    }

    @Override
    public List<StoreInventoryDTO> findStoreInventory() {
        return baseMapper.findStoreInventory();
    }
}




