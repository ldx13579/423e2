package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("garbage_type")
public class GarbageType extends BaseEntity {

    private String name;

    private String description;

    private String color;

    private String icon;

    private Integer sort;
}
