package com.garbage.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class AppointmentDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotBlank(message = "垃圾类型不能为空")
    private String garbageType;

    private String description;

    @NotBlank(message = "地址不能为空")
    private String address;

    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointmentTime;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    private String remark;
}
