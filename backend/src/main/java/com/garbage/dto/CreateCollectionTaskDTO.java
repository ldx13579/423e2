package com.garbage.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class CreateCollectionTaskDTO {

    @NotNull(message = "投放点ID不能为空")
    private Long dropPointId;

    private Integer fillLevel;

    private LocalDateTime appointmentTime;

    private String remark;

    private String route;
}
