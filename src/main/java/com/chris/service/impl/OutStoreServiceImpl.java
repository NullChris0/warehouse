package com.chris.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.dto.OutstoreDTO;
import com.chris.entity.po.OutStore;
import com.chris.service.OutStoreService;
import com.chris.mapper.OutStoreMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【out_store(出库单)】的数据库操作Service实现
* @createDate 2025-08-27 09:30:57
*/
@Service
public class OutStoreServiceImpl extends ServiceImpl<OutStoreMapper, OutStore>
    implements OutStoreService{

    @Override
    public IPage<OutstoreDTO> defaultPageList(IPage<OutstoreDTO> page, OutstoreDTO dto) {
        return baseMapper.defaultPageList(page, dto);
    }
}




