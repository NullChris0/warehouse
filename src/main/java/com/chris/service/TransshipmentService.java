package com.chris.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chris.entity.dto.TransferAddDTO;
import com.chris.entity.po.Transshipment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.chris.entity.vo.TransshipmentVO;

import java.util.Map;

/**
* @author qiaoy
* @description 针对表【transshipment】的数据库操作Service
* @createDate 2025-11-11 22:58:22
*/
public interface TransshipmentService extends IService<Transshipment> {

    IPage<TransshipmentVO> defaultPageList(IPage<TransshipmentVO> page, Map<String, Object> dto);

    Boolean productNumCheck(String productNum);

    Boolean addTransfer(TransferAddDTO dto);
}
