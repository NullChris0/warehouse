package com.chris.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.po.Transshipment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chris.entity.vo.TransshipmentVO;
import org.apache.ibatis.annotations.Param;

/**
* @author qiaoy
* @description 针对表【transshipment】的数据库操作Mapper
* @createDate 2025-11-11 22:58:22
* @Entity com.chris.entity.po.Transshipment
*/
public interface TransshipmentMapper extends BaseMapper<Transshipment> {

    IPage<TransshipmentVO> defaultPageList(IPage<TransshipmentVO> page, @Param("dto")TransshipmentVO dto);
}




