package com.crowdwatch.barm.infrastructure.mappers;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Stop;
import com.crowdwatch.barm.domain.models.value_objects.GPSLocation;
import com.crowdwatch.barm.interfaces.resources.request.StopRequest;
import com.crowdwatch.barm.interfaces.resources.response.StopResponse;

public abstract class StopMapper {
    public static Stop mapFromStopRequestToStop(StopRequest request) {
        return Stop
            .builder()
            .name(request.name())
            .location(GPSLocation
                .builder()
                .latitude(request.latitude())
                .longitude(request.longitude())
                .build()
            )
            .build();
    }
    public static StopResponse mapFromStopToStopResponse(Stop stop) {
        return StopResponse
            .builder()
            .code(stop.getCode())
            .name(stop.getName())
            .latitude(stop.getLocation().getLatitude())
            .longitude(stop.getLocation().getLongitude())
            .position(stop.getPosition())
            .build();
    }

    public static List<Stop> mapListFromStopRequestToStop(
        List<StopRequest> request
    ) {
        return request.stream()
            .map(StopMapper::mapFromStopRequestToStop)
            .toList();
    }

    public static List<StopResponse> mapListFromStopToStopResponse(
        List<Stop> stops
    ) {
        return stops.stream()
            .map(StopMapper::mapFromStopToStopResponse)
            .toList();
    }
}
