package com.garbage.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DropPointVO {

    private Long id;

    private String name;

    private String address;

    private BigDecimal longitude;

    private BigDecimal latitude;

    private String openTime;

    private String closeTime;

    private String description;

    private String image;

    private Integer status;

    private Integer fillLevel;

    private Integer statusCode;

    private String statusText;
}
