package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.dto.InstoreDTO;
import com.chris.entity.po.InStore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【in_store(入库单)】的数据库操作Mapper
* @createDate 2025-08-27 09:30:55
* @Entity com.chris.entity.po.InStore
*/
public interface InStoreMapper extends BaseMapper<InStore> {

    IPage<InstoreDTO> defaultPageList(IPage<InstoreDTO> page, @Param("dto") InstoreDTO dto);
}




