package com.crowdwatch.barm.interfaces.resources.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record BusDriverRequest(
    @NotNull(message = "code cannot be null")
    @NotEmpty(message = "code cannot be empty")
    @NotBlank(message = "code cannot be blank")
    String code,
    @NotNull(message = "firstName cannot be null")
    @NotEmpty(message = "firstName cannot be empty")
    @NotBlank(message = "firstName cannot be blank")
    String firstName,

    @NotNull(message = "lastName cannot be null")
    @NotEmpty(message = "lastName cannot be empty")
    @NotBlank(message = "lastName cannot be blank")
    String lastName,
    String licenseNumber,
    String password
) {}
