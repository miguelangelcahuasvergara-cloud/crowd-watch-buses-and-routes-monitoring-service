package com.crowdwatch.barm.interfaces.resources.request;

import java.util.List;

import jakarta.validation.Valid;

public record SaveBusStopsRequest(
    @Valid
    List<StopRequest> busStops
) {}