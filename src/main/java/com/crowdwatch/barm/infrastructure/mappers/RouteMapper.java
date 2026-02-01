package com.crowdwatch.barm.infrastructure.mappers;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.interfaces.resources.request.RouteRequest;
import com.crowdwatch.barm.interfaces.resources.response.RouteResponse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class RouteMapper {
    public static Route mapFromRouteRequestToRoute(RouteRequest request) {
        return Route
            .builder()
            .name(request.name())
            .description(request.description())
            .centerControlOperatorCode(request.centerControlOperatorCode())
            .build();
    }

    public static RouteResponse mapFromRouteDataToRouteResponse(Route route) {
        return RouteResponse
            .builder()
            .code(route.getCode())
            .name(route.getName())
            .description(route.getDescription())
            .organizationCode(route.getOrganizationCode())
            .centerControlOperatorCode(route.getCenterControlOperatorCode())
            .build();
    }

    public static RouteResponse mapFromRouteAllDataToRouteResponse(Route route) {
        return RouteResponse
            .builder()
            .code(route.getCode())
            .name(route.getName())
            .description(route.getDescription())
            .organizationCode(route.getOrganizationCode())
            .centerControlOperatorCode(route.getCenterControlOperatorCode())
            .build();
    }

    public static List<RouteResponse> mapListFromRouteDataToRouteResponse(
        List<Route> routes
    ) {
        return routes.stream()
            .map(RouteMapper::mapFromRouteDataToRouteResponse)
            .toList();
    }
}
