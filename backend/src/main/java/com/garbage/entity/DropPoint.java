package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("drop_point")
public class DropPoint extends BaseEntity {

    private String name;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String openTime;

    private String closeTime;

    private String description;

    private String image;

    private Integer status;
}
