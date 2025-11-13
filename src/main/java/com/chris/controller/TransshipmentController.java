package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.entity.dto.ProductDTO;
import com.chris.entity.po.Brand;
import com.chris.entity.po.Store;
import com.chris.entity.vo.TransshipmentVO;
import com.chris.service.BrandService;
import com.chris.service.ProductService;
import com.chris.service.StoreService;
import com.chris.service.TransshipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "调货模块")
@RestController
@RequestMapping("transshipment")
@RequiredArgsConstructor
public class TransshipmentController {

    private final TransshipmentService transshipmentService;
    private final StoreService storeService;
    private final ProductService productService;
    private final BrandService brandService;

    @Operation(summary = "调货分页查询")
    @GetMapping("transshipment-page-list")
    public Result<IPage<TransshipmentVO>> transshipmentPageList(Map<String, Object> dto) {
        IPage<TransshipmentVO> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(transshipmentService.defaultPageList(page, dto));
    }

    @Operation(summary = "仓库列表")
    @GetMapping("store-list")
    public Result<List<Store>> storeList() {
        return Result.ok(storeService.list());
    }

    @Operation(summary = "商品分页查询")
    @GetMapping("product-page-list")
    public Result<IPage<ProductDTO>> productPageList(ProductDTO query) {
        IPage<ProductDTO> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(productService.defaultPageList(page, query));
    }

    @Operation(summary = "品牌列表")
    @GetMapping("brand-list")
    public Result<List<Brand>> brandList() {
        return Result.ok(brandService.list());
    }
}
