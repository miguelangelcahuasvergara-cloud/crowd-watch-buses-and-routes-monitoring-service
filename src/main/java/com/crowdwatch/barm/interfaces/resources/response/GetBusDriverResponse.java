package com.crowdwatch.barm.interfaces.resources.response;

import lombok.Builder;

@Builder
public record GetBusDriverResponse(
    String code,
    String firstName,
    String lastName,
    String licenseNumber,
    Long capacity,
    String routeCode,
    String busCode,
    String centerControlOperatorCode
) {}
