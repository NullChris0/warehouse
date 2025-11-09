package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.core.entity.po.Role;
import com.chris.entity.dto.ProductDTO;
import com.chris.entity.po.Product;
import com.chris.service.ProductService;
import com.chris.service.impl.ProductServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "商品管理模块")
@RestController
@RequestMapping("product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "商品分页查询")
    @GetMapping("product-page-list")
    public Result<IPage<ProductDTO>> productPageList(ProductDTO query) {
        IPage<ProductDTO> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(productService.defaultPageList(page, query));
    }
}
