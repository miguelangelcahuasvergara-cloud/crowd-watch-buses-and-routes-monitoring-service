package com.crowdwatch.barm.interfaces.resources.request;

import com.crowdwatch.barm.domain.models.enums.BusStatus;
import com.crowdwatch.barm.infrastructure.config.constraints.annotations.StringMatchesEnum;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record BusRequest(
    @NotNull(message = "licencePlate cannot be null")
    @NotEmpty(message = "licencePlate cannot be empty")
    @NotBlank(message = "licencePlate cannot be blank")
    String licencePlate,

    @Min(value = 30, message = "capacity must be higher or equal than 30")
    @Max(value = 50, message = "capacity must be lower or equal than 50")
    Long capacity,

    @NotNull(message = "status cannot be null")
    @StringMatchesEnum(
        enumClass = BusStatus.class,
        message = "status is not a valid enum constant"
    )
    String status
) {}
