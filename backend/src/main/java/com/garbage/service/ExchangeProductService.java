package com.garbage.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.garbage.entity.ExchangeProduct;

import java.util.List;

public interface ExchangeProductService extends IService<ExchangeProduct> {
    
    List<ExchangeProduct> getAvailableProducts();
    
    Page<ExchangeProduct> getProductPage(Integer pageNum, Integer pageSize, String keyword);
    
    ExchangeProduct getProductDetail(Long id);
    
    boolean deductStock(Long productId, Integer quantity);
}
