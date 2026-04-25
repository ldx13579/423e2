package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.dto.ExchangeDTO;
import com.garbage.entity.ExchangeProduct;
import com.garbage.entity.ExchangeRecord;
import com.garbage.service.ExchangeProductService;
import com.garbage.service.ExchangeRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/exchange")
public class ExchangeController {

    @Autowired
    private ExchangeProductService exchangeProductService;

    @Autowired
    private ExchangeRecordService exchangeRecordService;

    @GetMapping("/products")
    public Result<List<ExchangeProduct>> getAvailableProducts() {
        List<ExchangeProduct> list = exchangeProductService.getAvailableProducts();
        return Result.success(list);
    }

    @GetMapping("/products/page")
    public Result<Page<ExchangeProduct>> getProductPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<ExchangeProduct> page = exchangeProductService.getProductPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    @GetMapping("/products/{id}")
    public Result<ExchangeProduct> getProductDetail(@PathVariable Long id) {
        ExchangeProduct product = exchangeProductService.getProductDetail(id);
        return Result.success(product);
    }

    @PostMapping("/exchange")
    public Result<ExchangeRecord> exchangeProduct(@RequestBody @Valid ExchangeDTO dto) {
        try {
            ExchangeRecord record = exchangeRecordService.exchangeProduct(dto);
            return Result.success("兑换成功", record);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/records/{userId}")
    public Result<Page<ExchangeRecord>> getUserExchangeRecord(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ExchangeRecord> page = exchangeRecordService.getUserExchangeRecord(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/records/detail/{id}")
    public Result<ExchangeRecord> getExchangeDetail(@PathVariable Long id) {
        ExchangeRecord record = exchangeRecordService.getExchangeDetail(id);
        return Result.success(record);
    }
}
