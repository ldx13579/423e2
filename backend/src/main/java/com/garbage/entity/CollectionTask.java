package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("collection_task")
public class CollectionTask extends BaseEntity {

    private String taskNo;

    private Long dropPointId;

    private Long vehicleId;

    private Long driverId;

    private Integer fillLevel;

    private LocalDateTime appointmentTime;

    private LocalDateTime actualStartTime;

    private LocalDateTime actualEndTime;

    private Integer status;

    private String remark;

    private String route;
}
