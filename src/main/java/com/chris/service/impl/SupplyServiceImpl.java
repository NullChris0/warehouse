package com.chris.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.Supply;
import com.chris.service.SupplyService;
import com.chris.mapper.SupplyMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【supply(供货商)】的数据库操作Service实现
* @createDate 2025-08-27 09:31:21
*/
@Service
public class SupplyServiceImpl extends ServiceImpl<SupplyMapper, Supply>
    implements SupplyService{

}




