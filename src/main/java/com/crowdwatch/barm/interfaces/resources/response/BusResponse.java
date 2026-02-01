package com.crowdwatch.barm.interfaces.resources.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Builder;

@Builder
@JsonInclude(Include.NON_NULL)
public record BusResponse(
    String code,
    String licencePlate,
    Long capacity,
    RouteResponse route,
    BusDriverResponse busDriver,
    String status,
    String organizationCode
) {}
