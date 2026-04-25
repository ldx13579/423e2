package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("garbage_info")
public class GarbageInfo extends BaseEntity {

    private String name;

    private Long typeId;

    private String description;

    private String image;

    private String tips;

    private Integer searchCount;
}
