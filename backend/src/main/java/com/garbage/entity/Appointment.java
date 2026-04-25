package com.garbage.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("appointment")
public class Appointment extends BaseEntity {

    private Long userId;

    private String garbageType;

    private String description;

    private String address;

    private LocalDateTime appointmentTime;

    private String contactName;

    private String contactPhone;

    private Integer status;

    private String remark;

    private LocalDateTime completeTime;
}
