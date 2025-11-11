package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.dto.OutstoreDTO;
import com.chris.entity.po.OutStore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【out_store(出库单)】的数据库操作Mapper
* @createDate 2025-08-27 09:30:57
* @Entity com.chris.entity.po.OutStore
*/
public interface OutStoreMapper extends BaseMapper<OutStore> {

    IPage<OutstoreDTO> defaultPageList(IPage<OutstoreDTO> page, @Param("dto") OutstoreDTO dto);
}




