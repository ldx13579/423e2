package com.garbage.service;

import com.garbage.entity.ExchangeRecord;
import com.garbage.entity.PointsProduct;

import java.util.List;

public interface PointsProductService {
    List<PointsProduct> getAllProducts();
    List<PointsProduct> getAvailableProducts();
    List<PointsProduct> getAvailableProductsByType(PointsProduct.ProductType type);
    PointsProduct getProductById(Long id);
    ExchangeRecord exchangeProduct(Long userId, Long productId, Integer quantity, String address, String receiverName, String receiverPhone);
    List<ExchangeRecord> getUserExchangeRecords(Long userId);
    ExchangeRecord getExchangeRecordById(Long id);
    ExchangeRecord updateExchangeStatus(Long id, ExchangeRecord.Status status);
    PointsProduct createProduct(PointsProduct product);
    PointsProduct updateProduct(Long id, PointsProduct product);
    void deleteProduct(Long id);
}
