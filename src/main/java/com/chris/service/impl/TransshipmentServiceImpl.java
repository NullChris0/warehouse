package com.chris.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chris.core.exception.ServiceException;
import com.chris.entity.dto.TransferAddDTO;
import com.chris.entity.po.Product;
import com.chris.entity.po.Transshipment;
import com.chris.entity.vo.TransshipmentVO;
import com.chris.mapper.ProductMapper;
import com.chris.service.TransshipmentService;
import com.chris.mapper.TransshipmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.chris.core.constant.Constants.M_TRANS;

import java.util.Map;

/**
* @author qiaoy
* @description 针对表【transshipment】的数据库操作Service实现
* @createDate 2025-11-11 22:58:22
*/
@Service
@RequiredArgsConstructor
public class TransshipmentServiceImpl extends ServiceImpl<TransshipmentMapper, Transshipment>
    implements TransshipmentService{

    private final ProductMapper productMapper;
    private final TransshipmentMapper transshipmentMapper;

    @Override
    public IPage<TransshipmentVO> defaultPageList(IPage<TransshipmentVO> page, Map<String, Object> dto) {
        TransshipmentVO query = new TransshipmentVO();
        BeanUtil.copyProperties(dto, query);
        Map<String, Object> queryParams = query.getParams();
        queryParams.put("targetStoreId", dto.get("targetStoreId"));
        queryParams.put("sourceStoreId", dto.get("sourceStoreId"));
        return baseMapper.defaultPageList(page, query);
    }

    @Override
    public Boolean productNumCheck(String productNum) {
        // 校验目标仓库是否存在相同商品编号
        return 0 == productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getProductNum, productNum)
        );
    }

    private Product verifyAddParams(TransferAddDTO dto) {
        // 1. 校验源仓库库存
        Product sourceProduct = productMapper.selectById(dto.getSourceProductId());
        if (sourceProduct == null) {
            throw new ServiceException(M_TRANS, 500, "源商品不存在", null, dto.getSourceProductId());
        }
        if (sourceProduct.getProductInvent() < dto.getTransNum() || dto.getTransNum() <= 0) {
            throw new ServiceException(M_TRANS, 500, "调货数量超过当前库存并且调货数量必须大于0", null, dto.getTransNum());
        }
        // 2. 校验商品编号唯一性
        Long count = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getProductNum, dto.getTargetProductNum())
        );
        if (count > 0) {
            throw new ServiceException(M_TRANS, 500, "商品编号已存在", null, dto.getTargetProductNum());
        }
        return sourceProduct;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addTransfer(TransferAddDTO dto) {
        Product sourceProduct = verifyAddParams(dto);
        // 减少源仓库库存
        productMapper.reduceInventory(
                dto.getSourceStoreId(),
                dto.getSourceProductId(),
                dto.getTransNum()
        );
        // 在目标仓库创建新商品
        Product targetProduct = new Product();
        BeanUtils.copyProperties(sourceProduct, targetProduct);
        targetProduct.setProductId(null) // ID自增
                .setStoreId(dto.getTargetStoreId())
                .setProductNum(dto.getTargetProductNum())
                .setProductInvent(dto.getTransNum())
                .setCreateTime(LocalDateTimeUtil.now())
                .setUpdateTime(LocalDateTimeUtil.now());
        productMapper.insert(targetProduct);

        // 创建调货单记录
        Transshipment transshipment = new Transshipment()
                .setTargetStoreId(dto.getTargetStoreId())
                .setSourceStoreId(dto.getSourceStoreId())
                .setTargetProductId(targetProduct.getProductId())
                .setSourceProductId(dto.getSourceProductId())
                .setTransNum(dto.getTransNum())
                // TODO: 这个接口只能新增未完成的调货单
                .setAuditState("1"); // 已完成
        transshipmentMapper.insert(transshipment);
        return true;
    }
}




