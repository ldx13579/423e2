package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("driver")
public class Driver extends BaseEntity {

    private String name;

    private String phone;

    private String licenseNumber;

    private Integer status;

    private String remark;
}
