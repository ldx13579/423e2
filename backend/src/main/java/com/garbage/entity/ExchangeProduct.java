package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exchange_product")
public class ExchangeProduct extends BaseEntity {

    private String name;

    private String description;

    private String image;

    private BigDecimal points;

    private Integer stock;

    private Integer status;

    private Integer sort;
}
