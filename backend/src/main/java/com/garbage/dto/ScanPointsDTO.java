package com.garbage.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ScanPointsDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "投放点ID不能为空")
    private Long dropPointId;

    private BigDecimal points;

    private String description;
}
