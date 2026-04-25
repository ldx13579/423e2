package com.garbage.controller;

import com.garbage.common.Result;
import com.garbage.entity.ExchangeRecord;
import com.garbage.entity.PointsProduct;
import com.garbage.service.PointsProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points-products")
public class PointsProductController {

    @Autowired
    private PointsProductService pointsProductService;

    @GetMapping
    public Result<List<PointsProduct>> getAvailableProducts() {
        List<PointsProduct> products = pointsProductService.getAvailableProducts();
        return Result.success(products);
    }

    @GetMapping("/all")
    public Result<List<PointsProduct>> getAllProducts() {
        List<PointsProduct> products = pointsProductService.getAllProducts();
        return Result.success(products);
    }

    @GetMapping("/type/{type}")
    public Result<List<PointsProduct>> getProductsByType(@PathVariable PointsProduct.ProductType type) {
        List<PointsProduct> products = pointsProductService.getAvailableProductsByType(type);
        return Result.success(products);
    }

    @GetMapping("/{id}")
    public Result<PointsProduct> getProductById(@PathVariable Long id) {
        PointsProduct product = pointsProductService.getProductById(id);
        if (product == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(product);
    }

    @PostMapping("/exchange")
    public Result<ExchangeRecord> exchangeProduct(@RequestBody ExchangeRequest request) {
        try {
            ExchangeRecord record = pointsProductService.exchangeProduct(
                    request.getUserId(),
                    request.getProductId(),
                    request.getQuantity(),
                    request.getAddress(),
                    request.getReceiverName(),
                    request.getReceiverPhone()
            );
            return Result.success("兑换成功", record);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/exchange/history/{userId}")
    public Result<List<ExchangeRecord>> getUserExchangeHistory(@PathVariable Long userId) {
        List<ExchangeRecord> records = pointsProductService.getUserExchangeRecords(userId);
        return Result.success(records);
    }

    @GetMapping("/exchange/{id}")
    public Result<ExchangeRecord> getExchangeRecord(@PathVariable Long id) {
        ExchangeRecord record = pointsProductService.getExchangeRecordById(id);
        if (record == null) {
            return Result.error(404, "兑换记录不存在");
        }
        return Result.success(record);
    }

    @PutMapping("/exchange/{id}/status")
    public Result<ExchangeRecord> updateExchangeStatus(
            @PathVariable Long id,
            @RequestParam ExchangeRecord.Status status) {
        ExchangeRecord record = pointsProductService.updateExchangeStatus(id, status);
        if (record == null) {
            return Result.error(404, "兑换记录不存在");
        }
        return Result.success("状态更新成功", record);
    }

    @PostMapping
    public Result<PointsProduct> createProduct(@RequestBody PointsProduct product) {
        PointsProduct created = pointsProductService.createProduct(product);
        return Result.success("创建成功", created);
    }

    @PutMapping("/{id}")
    public Result<PointsProduct> updateProduct(@PathVariable Long id, @RequestBody PointsProduct product) {
        PointsProduct updated = pointsProductService.updateProduct(id, product);
        if (updated == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        pointsProductService.deleteProduct(id);
        return Result.success();
    }

    public static class ExchangeRequest {
        private Long userId;
        private Long productId;
        private Integer quantity = 1;
        private String address;
        private String receiverName;
        private String receiverPhone;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getReceiverPhone() {
            return receiverPhone;
        }

        public void setReceiverPhone(String receiverPhone) {
            this.receiverPhone = receiverPhone;
        }
    }
}
