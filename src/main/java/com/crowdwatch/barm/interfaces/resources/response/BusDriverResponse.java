package com.crowdwatch.barm.interfaces.resources.response;

import lombok.Builder;

@Builder
public record BusDriverResponse(
    String code,
    String firstName,
    String lastName,
    String licenseNumber,
    BusResponse assignedBus
) {}
