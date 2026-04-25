package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_record")
public class ExchangeRecord extends BaseEntity {

    private Long userId;

    private Long productId;

    private String productName;

    private Integer quantity;

    private BigDecimal totalPoints;

    private Integer status;

    private LocalDateTime exchangeTime;

    private String remark;
}
