package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.entity.dto.BuyListDTO;
import com.chris.entity.po.Store;
import com.chris.service.BuyListService;
import com.chris.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "采购模块")
@RestController
@RequestMapping("purchase")
@RequiredArgsConstructor
public class PurchaseController {

    private final BuyListService buyListService;
    private final StoreService storeService;

    @Operation(summary = "采购分页查询")
    @GetMapping("purchase-page-list")
    public Result<IPage<BuyListDTO>> purchasePageList(BuyListDTO dto) {
        IPage<BuyListDTO> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(buyListService.defaultPageList(page, dto));
    }

    @Operation(summary = "仓库列表")
    @GetMapping("store-list")
    public Result<List<Store>> storeList() {
        return Result.ok(storeService.list());
    }

}
