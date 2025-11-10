package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.dto.BuyListDTO;
import com.chris.entity.po.BuyList;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【buy_list(采购单)】的数据库操作Mapper
* @createDate 2025-08-27 09:30:51
* @Entity com.chris.entity.po.BuyList
*/
public interface BuyListMapper extends BaseMapper<BuyList> {

    IPage<BuyListDTO> defaultPageList(IPage<BuyListDTO> page, @Param("dto") BuyListDTO dto);
}




