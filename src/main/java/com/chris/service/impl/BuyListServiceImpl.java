package com.chris.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.dto.BuyListDTO;
import com.chris.entity.po.BuyList;
import com.chris.service.BuyListService;
import com.chris.mapper.BuyListMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【buy_list(采购单)】的数据库操作Service实现
* @createDate 2025-08-27 09:30:51
*/
@Service
public class BuyListServiceImpl extends ServiceImpl<BuyListMapper, BuyList>
    implements BuyListService{

    @Override
    public IPage<BuyListDTO> defaultPageList(IPage<BuyListDTO> page, BuyListDTO dto) {
        return baseMapper.defaultPageList(page, dto);
    }
}




