package com.garbage.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.garbage.dto.ExchangeDTO;
import com.garbage.entity.ExchangeProduct;
import com.garbage.entity.ExchangeRecord;
import com.garbage.entity.PointsRecord;
import com.garbage.entity.User;
import com.garbage.mapper.ExchangeRecordMapper;
import com.garbage.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ExchangeRecordServiceImpl extends ServiceImpl<ExchangeRecordMapper, ExchangeRecord> implements ExchangeRecordService {

    @Autowired
    private UserService userService;

    @Autowired
    private ExchangeProductService exchangeProductService;

    @Autowired
    private PointsRecordService pointsRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExchangeRecord exchangeProduct(ExchangeDTO dto) {
        User user = userService.getUserById(dto.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        ExchangeProduct product = exchangeProductService.getProductDetail(dto.getProductId());
        if (product == null) {
            throw new RuntimeException("商品不存在");
        }

        if (product.getStatus() != 1) {
            throw new RuntimeException("商品已下架");
        }

        if (product.getStock() < dto.getQuantity()) {
            throw new RuntimeException("商品库存不足");
        }

        BigDecimal totalPoints = product.getPoints().multiply(new BigDecimal(dto.getQuantity()));
        if (user.getPoints().compareTo(totalPoints) < 0) {
            throw new RuntimeException("积分不足");
        }

        boolean updatePointsSuccess = userService.updatePoints(dto.getUserId(), totalPoints, 2);
        if (!updatePointsSuccess) {
            throw new RuntimeException("更新用户积分失败");
        }

        boolean deductStockSuccess = exchangeProductService.deductStock(dto.getProductId(), dto.getQuantity());
        if (!deductStockSuccess) {
            throw new RuntimeException("扣除商品库存失败");
        }

        PointsRecord pointsRecord = new PointsRecord();
        pointsRecord.setUserId(dto.getUserId());
        pointsRecord.setPoints(totalPoints.negate());
        pointsRecord.setType(2);
        pointsRecord.setDescription("兑换商品：" + product.getName());
        pointsRecord.setOperationTime(LocalDateTime.now());
        pointsRecordService.save(pointsRecord);

        ExchangeRecord exchangeRecord = new ExchangeRecord();
        exchangeRecord.setUserId(dto.getUserId());
        exchangeRecord.setProductId(dto.getProductId());
        exchangeRecord.setProductName(product.getName());
        exchangeRecord.setQuantity(dto.getQuantity());
        exchangeRecord.setTotalPoints(totalPoints);
        exchangeRecord.setStatus(0);
        exchangeRecord.setExchangeTime(LocalDateTime.now());
        exchangeRecord.setRemark(dto.getRemark());

        this.save(exchangeRecord);
        return exchangeRecord;
    }

    @Override
    public Page<ExchangeRecord> getUserExchangeRecord(Long userId, Integer pageNum, Integer pageSize) {
        Page<ExchangeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExchangeRecord::getUserId, userId)
               .orderByDesc(ExchangeRecord::getExchangeTime);
        return this.page(page, wrapper);
    }

    @Override
    public ExchangeRecord getExchangeDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean updateExchangeStatus(Long id, Integer status, String remark) {
        ExchangeRecord record = this.getById(id);
        if (record == null) {
            throw new RuntimeException("兑换记录不存在");
        }

        record.setStatus(status);
        if (remark != null && !remark.isEmpty()) {
            record.setRemark(remark);
        }

        if (status == 1) {
            record.setCompleteTime(LocalDateTime.now());
        }

        return this.updateById(record);
    }
}
