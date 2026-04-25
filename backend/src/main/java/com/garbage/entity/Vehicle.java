package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("vehicle")
public class Vehicle extends BaseEntity {

    private String plateNumber;

    private String model;

    private Integer capacity;

    private Integer status;

    private String location;

    private String remark;
}
