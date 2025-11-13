package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.entity.dto.ProductDTO;
import com.chris.entity.dto.TransferAddDTO;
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
import org.springframework.web.bind.annotation.*;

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

    @Operation(summary = "调货源编号校验")
    @GetMapping("product-num-check")
    public Result<Boolean> checkProductNum(String productNum) {
        return Result.ok(transshipmentService.productNumCheck(productNum));
    }

    @PostMapping("transshipment-add")
    public Result<Boolean> addTransfer(@RequestBody TransferAddDTO dto) {
        return Result.ok(transshipmentService.addTransfer(dto));
    }


}
/*
* Implement Note
* 在商品列表界面，可以点击调货按钮，此时前端路由会推到调货管理-调货列表，
* 让你在商品页中选择需要调货的商品。你查看的是哪个仓库的商品列表，这个就是目的仓库
* 确实符合常识，商品列表是哪个仓库，点击调货就是向这个仓库调。因此不能自调
* */