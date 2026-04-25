package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("drop_point_status")
public class DropPointStatus extends BaseEntity {

    private Long dropPointId;

    private Integer fillLevel;

    private LocalDateTime lastUpdateTime;

    private Integer status;

    private String remark;
}
