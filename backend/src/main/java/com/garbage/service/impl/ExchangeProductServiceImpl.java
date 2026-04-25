package com.garbage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.entity.ExchangeProduct;
import com.garbage.mapper.ExchangeProductMapper;
import com.garbage.service.ExchangeProductService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ExchangeProductServiceImpl extends ServiceImpl<ExchangeProductMapper, ExchangeProduct> implements ExchangeProductService {

    @Override
    public List<ExchangeProduct> getAvailableProducts() {
        LambdaQueryWrapper<ExchangeProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExchangeProduct::getStatus, 1)
               .gt(ExchangeProduct::getStock, 0)
               .orderByAsc(ExchangeProduct::getSort)
               .orderByDesc(ExchangeProduct::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public Page<ExchangeProduct> getProductPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<ExchangeProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExchangeProduct> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ExchangeProduct::getName, keyword)
                   .or()
                   .like(ExchangeProduct::getDescription, keyword);
        }
        
        wrapper.orderByAsc(ExchangeProduct::getSort)
               .orderByDesc(ExchangeProduct::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public ExchangeProduct getProductDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean deductStock(Long productId, Integer quantity) {
        LambdaUpdateWrapper<ExchangeProduct> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ExchangeProduct::getId, productId)
               .ge(ExchangeProduct::getStock, quantity)
               .setSql("stock = stock - " + quantity);
        return this.update(wrapper);
    }
}
