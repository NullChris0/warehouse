package com.chris.controller;

import com.chris.core.entity.Result;
import com.chris.core.entity.dto.StoreInventoryDTO;
import com.chris.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "统计模块")
@RestController
@RequestMapping("statistics")
public class StatisticController {
    @Autowired
    private ProductService productService;

    @Operation(summary = "在存库存信息")
    @GetMapping("store-invent")
    public Result<List<StoreInventoryDTO>> storeInvent() {
        List<StoreInventoryDTO> inventoryList = productService.findStoreInventory();
        return Result.ok(inventoryList);
    }
}
