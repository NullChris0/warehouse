package com.chris.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.Brand;
import com.chris.service.BrandService;
import com.chris.mapper.BrandMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【brand(品牌)】的数据库操作Service实现
* @createDate 2025-08-27 09:30:48
*/
@Service
public class BrandServiceImpl extends ServiceImpl<BrandMapper, Brand>
    implements BrandService{

}




