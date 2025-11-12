package com.chris.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.Store;
import com.chris.service.StoreService;
import com.chris.mapper.StoreMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【store(仓库表)】的数据库操作Service实现
* @createDate 2025-08-27 09:31:18
*/
@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store>
    implements StoreService{

    @Override
    public IPage<Store> defaultPageList(IPage<Store> page, Store store) {
        return baseMapper.defaultPageList(page, store);
    }
}




