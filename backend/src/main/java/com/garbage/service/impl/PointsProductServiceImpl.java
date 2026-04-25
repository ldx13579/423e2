package com.garbage.service.impl;

import com.garbage.entity.ExchangeRecord;
import com.garbage.entity.PointsProduct;
import com.garbage.entity.User;
import com.garbage.repository.ExchangeRecordRepository;
import com.garbage.repository.PointsProductRepository;
import com.garbage.repository.UserRepository;
import com.garbage.service.PointsProductService;
import com.garbage.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PointsProductServiceImpl implements PointsProductService {

    @Autowired
    private PointsProductRepository pointsProductRepository;

    @Autowired
    private ExchangeRecordRepository exchangeRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointsService pointsService;

    @Override
    public List<PointsProduct> getAllProducts() {
        return pointsProductRepository.findAll();
    }

    @Override
    public List<PointsProduct> getAvailableProducts() {
        return pointsProductRepository.findByAvailableTrueOrderBySortAsc();
    }

    @Override
    public List<PointsProduct> getAvailableProductsByType(PointsProduct.ProductType type) {
        return pointsProductRepository.findByAvailableTrueAndTypeOrderBySortAsc(type);
    }

    @Override
    public PointsProduct getProductById(Long id) {
        Optional<PointsProduct> productOpt = pointsProductRepository.findById(id);
        return productOpt.orElse(null);
    }

    @Override
    @Transactional
    public ExchangeRecord exchangeProduct(Long userId, Long productId, Integer quantity,
                                            String address, String receiverName, String receiverPhone) {
        Optional<PointsProduct> productOpt = pointsProductRepository.findById(productId);
        if (!productOpt.isPresent()) {
            throw new IllegalArgumentException("商品不存在");
        }
        
        PointsProduct product = productOpt.get();
        
        if (!product.getAvailable()) {
            throw new IllegalArgumentException("商品不可兑换");
        }
        
        if (quantity == null || quantity <= 0) {
            quantity = 1;
        }
        
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("库存不足");
        }
        
        int totalPoints = product.getPointsRequired() * quantity;
        
        Integer userPoints = pointsService.getUserPoints(userId);
        if (userPoints < totalPoints) {
            throw new IllegalArgumentException("积分不足");
        }
        
        pointsService.spendPoints(userId, totalPoints, "兑换商品: " + product.getName(), null);
        
        product.setStock(product.getStock() - quantity);
        product.setSold(product.getSold() + quantity);
        pointsProductRepository.save(product);
        
        Optional<User> userOpt = userRepository.findById(userId);
        
        ExchangeRecord record = new ExchangeRecord();
        record.setUser(userOpt.get());
        record.setProduct(product);
        record.setPointsSpent(totalPoints);
        record.setQuantity(quantity);
        record.setStatus(ExchangeRecord.Status.PENDING);
        record.setAddress(address);
        record.setReceiverName(receiverName);
        record.setReceiverPhone(receiverPhone);
        
        return exchangeRecordRepository.save(record);
    }

    @Override
    public List<ExchangeRecord> getUserExchangeRecords(Long userId) {
        return exchangeRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public ExchangeRecord getExchangeRecordById(Long id) {
        Optional<ExchangeRecord> recordOpt = exchangeRecordRepository.findById(id);
        return recordOpt.orElse(null);
    }

    @Override
    public ExchangeRecord updateExchangeStatus(Long id, ExchangeRecord.Status status) {
        Optional<ExchangeRecord> recordOpt = exchangeRecordRepository.findById(id);
        if (recordOpt.isPresent()) {
            ExchangeRecord record = recordOpt.get();
            record.setStatus(status);
            return exchangeRecordRepository.save(record);
        }
        return null;
    }

    @Override
    public PointsProduct createProduct(PointsProduct product) {
        return pointsProductRepository.save(product);
    }

    @Override
    public PointsProduct updateProduct(Long id, PointsProduct product) {
        Optional<PointsProduct> existingProductOpt = pointsProductRepository.findById(id);
        if (existingProductOpt.isPresent()) {
            PointsProduct existing = existingProductOpt.get();
            existing.setName(product.getName());
            existing.setDescription(product.getDescription());
            existing.setImage(product.getImage());
            existing.setPointsRequired(product.getPointsRequired());
            existing.setOriginalPrice(product.getOriginalPrice());
            existing.setStock(product.getStock());
            existing.setType(product.getType());
            existing.setAvailable(product.getAvailable());
            existing.setSort(product.getSort());
            return pointsProductRepository.save(existing);
        }
        return null;
    }

    @Override
    public void deleteProduct(Long id) {
        pointsProductRepository.deleteById(id);
    }
}
