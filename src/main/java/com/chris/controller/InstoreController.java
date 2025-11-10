package com.chris.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.core.entity.PageDomain;
import com.chris.core.entity.Result;
import com.chris.entity.dto.InstoreDTO;
import com.chris.entity.po.Store;
import com.chris.service.InStoreService;
import com.chris.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "入库模块")
@RestController
@RequestMapping("instore")
@RequiredArgsConstructor
public class InstoreController {

    private final StoreService storeService;
    private final InStoreService inStoreService;

    @Operation(summary = "入库分页查询")
    @GetMapping("instore-page-list")
    public Result<IPage<InstoreDTO>> instorePageList(InstoreDTO dto) {
        IPage<InstoreDTO> page = PageDomain.buildFromRequest().toPage();
        return Result.ok(inStoreService.defaultPageList(page, dto));
    }

    @Operation(summary = "仓库列表")
    @GetMapping("store-list")
    public Result<List<Store>> storeList() {
        return Result.ok(storeService.list());
    }

}
