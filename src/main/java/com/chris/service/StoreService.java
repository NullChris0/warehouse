package com.chris.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.po.Store;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author qiaoy
* @description 针对表【store(仓库表)】的数据库操作Service
* @createDate 2025-08-27 09:31:18
*/
public interface StoreService extends IService<Store> {

    IPage<Store> defaultPageList(IPage<Store> page, Store store);
}
