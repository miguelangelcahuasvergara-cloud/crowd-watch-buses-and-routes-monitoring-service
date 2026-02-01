package com.crowdwatch.barm.domain.services;

import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.response.RouteResponse;

import java.util.List;

public interface RouteService {
    Result<Route> addNewRoute(Route route, String organizationCode);
    Result<List<Route>> getRoutesByOrganizationCode(String organizationCode);
    Result<Route> updateRouteInformation(Route route, String routeCode);
    Result<String> deleteRouteByCode(String routeCode);
    Result<RouteResponse> getRouteDataByCode(String routeCode);
    Result<Route> getRouteDataOnlyByCode(String routeCode);
}
