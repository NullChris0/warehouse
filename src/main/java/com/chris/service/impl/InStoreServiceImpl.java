package com.chris.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.dto.InstoreDTO;
import com.chris.entity.po.InStore;
import com.chris.service.InStoreService;
import com.chris.mapper.InStoreMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【in_store(入库单)】的数据库操作Service实现
* @createDate 2025-08-27 09:30:55
*/
@Service
public class InStoreServiceImpl extends ServiceImpl<InStoreMapper, InStore>
    implements InStoreService{

    @Override
    public IPage<InstoreDTO> defaultPageList(IPage<InstoreDTO> page, InstoreDTO dto) {
        return baseMapper.defaultPageList(page, dto);
    }
}




