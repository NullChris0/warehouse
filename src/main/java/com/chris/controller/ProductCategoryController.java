package com.chris.controller;

import com.chris.core.entity.Result;
import com.chris.entity.po.ProductType;
import com.chris.service.ProductTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "商品分类模块")
@RestController
@RequestMapping("productCategory")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductTypeService productTypeService;

    @Operation(summary = "展示分类树")
    @GetMapping("product-category-tree")
    public Result<List<ProductType>> productCategoryTree() {
        return Result.ok(productTypeService.treeList());
    }

}
