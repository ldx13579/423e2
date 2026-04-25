package com.garbage.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class AssignTaskDTO {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotNull(message = "车辆ID不能为空")
    private Long vehicleId;

    @NotNull(message = "司机ID不能为空")
    private Long driverId;

    private LocalDateTime appointmentTime;

    private String remark;
}
