package com.chris.controller;

import com.chris.core.entity.Result;
import com.chris.entity.po.Store;
import com.chris.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "出库模块")
@RestController
@RequestMapping("outstore")
@RequiredArgsConstructor
public class OutstoreController {

    private final StoreService storeService;

    @Operation(summary = "出库分页查询")
    @GetMapping("outstore-page-list")
    public String outstorePageList() {
        return "出库分页查询";
    }

    @Operation(summary = "仓库列表")
    @GetMapping("store-list")
    public Result<List<Store>> storeList() {
        return Result.ok(storeService.list());
    }

}
