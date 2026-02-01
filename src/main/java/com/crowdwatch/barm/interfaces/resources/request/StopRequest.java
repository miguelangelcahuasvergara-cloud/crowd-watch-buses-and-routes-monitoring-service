package com.crowdwatch.barm.interfaces.resources.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record StopRequest(
    @NotNull(message = "name cannot be null")
    @NotEmpty(message = "name cannot be empty")
    @NotBlank(message = "name cannot be blank")
    String name,

    @NotNull(message = "latitude cannot be null")
    @NotEmpty(message = "latitude cannot be empty")
    @NotBlank(message = "latitude cannot be blank")
    String latitude,

    @NotNull(message = "longitude cannot be null")
    @NotEmpty(message = "longitude cannot be empty")
    @NotBlank(message = "longitude cannot be blank")
    String longitude
) {}
