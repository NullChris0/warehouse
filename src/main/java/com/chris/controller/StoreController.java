package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.entity.po.Store;
import com.chris.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "仓库模块")
@RestController
@RequestMapping("store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @Operation(summary = "仓库分页查询")
    @GetMapping("store-page-list")
    public Result<IPage<Store>> storePageList(Store store) {
        IPage<Store> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(storeService.defaultPageList(page, store));
    }
}
