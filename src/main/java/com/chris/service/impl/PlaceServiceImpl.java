package com.chris.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.Place;
import com.chris.service.PlaceService;
import com.chris.mapper.PlaceMapper;
import org.springframework.stereotype.Service;

/**
* @author qiaoy
* @description 针对表【place(产地)】的数据库操作Service实现
* @createDate 2025-08-27 09:31:00
*/
@Service
public class PlaceServiceImpl extends ServiceImpl<PlaceMapper, Place>
    implements PlaceService{

}




