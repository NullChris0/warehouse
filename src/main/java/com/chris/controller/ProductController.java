package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.entity.dto.ProductDTO;
import com.chris.entity.po.*;
import com.chris.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "商品管理模块")
@RestController
@RequestMapping("product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final StoreService storeService;
    private final BrandService brandService;
    private final SupplyService supplyService;
    private final PlaceService placeService;
    private final UnitService unitService;
    private final ProductTypeService productTypeService;

    @Operation(summary = "商品分页查询")
    @GetMapping("product-page-list")
    public Result<IPage<ProductDTO>> productPageList(ProductDTO query) {
        IPage<ProductDTO> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(productService.defaultPageList(page, query));
    }

    // ==================== 搜索框和新增表单回显 ====================
    @Operation(summary = "仓库列表")
    @GetMapping("store-list")
    public Result<List<Store>> storeList() {
        return Result.ok(storeService.list());
    }

    @Operation(summary = "供应商列表")
    @GetMapping("supply-list")
    public Result<List<Supply>> supplyList() {
        return Result.ok(supplyService.lambdaQuery()
                .eq(Supply::getIsDelete, "0")
                .list());
    }

    @Operation(summary = "产地列表")
    @GetMapping("place-list")
    public Result<List<Place>> placeList() {
        return Result.ok(placeService.list());
    }

    @Operation(summary = "单位列表")
    @GetMapping("unit-list")
    public Result<List<Unit>> unitList() {
        return Result.ok(unitService.list());
    }

    @Operation(summary = "品牌列表")
    @GetMapping("brand-list")
    public Result<List<Brand>> brandList() {
        return Result.ok(brandService.list());
    }

    @Operation(summary = "商品种类层级列表")
    @GetMapping("category-tree")
    public Result<List<ProductType>> categoryTree() {
        return Result.ok(productTypeService.treeList());
    }
    // ==================== 搜索框和新增表单回显-结束 ====================

}
