package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.po.Store;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【store(仓库表)】的数据库操作Mapper
* @createDate 2025-08-27 09:31:18
* @Entity com.chris.entity.po.Store
*/
public interface StoreMapper extends BaseMapper<Store> {

    IPage<Store> defaultPageList(IPage<Store> page, @Param("dto") Store store);
}




