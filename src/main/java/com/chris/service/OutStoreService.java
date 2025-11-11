package com.chris.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.dto.OutstoreDTO;
import com.chris.entity.po.OutStore;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author qiaoy
* @description 针对表【out_store(出库单)】的数据库操作Service
* @createDate 2025-08-27 09:30:57
*/
public interface OutStoreService extends IService<OutStore> {
    IPage<OutstoreDTO> defaultPageList(IPage<OutstoreDTO> page, OutstoreDTO dto);
}
