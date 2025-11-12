package com.chris.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.entity.po.Transshipment;
import com.chris.entity.vo.TransshipmentVO;
import com.chris.service.TransshipmentService;
import com.chris.mapper.TransshipmentMapper;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
* @author qiaoy
* @description 针对表【transshipment】的数据库操作Service实现
* @createDate 2025-11-11 22:58:22
*/
@Service
public class TransshipmentServiceImpl extends ServiceImpl<TransshipmentMapper, Transshipment>
    implements TransshipmentService{

    @Override
    public IPage<TransshipmentVO> defaultPageList(IPage<TransshipmentVO> page, Map<String, Object> dto) {
        TransshipmentVO query = new TransshipmentVO();
        BeanUtil.copyProperties(dto, query);
        Map<String, Object> queryParams = query.getParams();
        queryParams.put("targetStoreId", dto.get("targetStoreId"));
        queryParams.put("sourceStoreId", dto.get("sourceStoreId"));
        return baseMapper.defaultPageList(page, query);
    }
}




