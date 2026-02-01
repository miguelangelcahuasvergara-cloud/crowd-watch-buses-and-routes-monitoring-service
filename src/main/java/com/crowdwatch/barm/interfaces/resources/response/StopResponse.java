package com.crowdwatch.barm.interfaces.resources.response;

import lombok.Builder;

@Builder
public record StopResponse(
    String code,
    String name,
    String latitude,
    String longitude,
    Integer position
) {}
