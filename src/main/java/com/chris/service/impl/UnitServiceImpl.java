package com.chris.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.Unit;
import com.chris.service.UnitService;
import com.chris.mapper.UnitMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【unit(规格单位表)】的数据库操作Service实现
* @createDate 2025-08-27 09:31:24
*/
@Service
public class UnitServiceImpl extends ServiceImpl<UnitMapper, Unit>
    implements UnitService{

}




