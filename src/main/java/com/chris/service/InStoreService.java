package com.chris.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.dto.InstoreDTO;
import com.chris.entity.po.InStore;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author qiaoy
* @description 针对表【in_store(入库单)】的数据库操作Service
* @createDate 2025-08-27 09:30:55
*/
public interface InStoreService extends IService<InStore> {

    IPage<InstoreDTO> defaultPageList(IPage<InstoreDTO> page, InstoreDTO dto);
}
