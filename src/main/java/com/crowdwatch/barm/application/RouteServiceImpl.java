package com.crowdwatch.barm.application;

import static java.util.Objects.isNull;

import java.util.List;
import java.util.Optional;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.domain.repositories.BusRepository;
import com.crowdwatch.barm.domain.repositories.RouteRepository;
import com.crowdwatch.barm.domain.repositories.StopRepository;
import com.crowdwatch.barm.domain.services.RouteService;
import com.crowdwatch.barm.infrastructure.clients.IaamClient;
import com.crowdwatch.barm.infrastructure.mappers.BusMapper;
import com.crowdwatch.barm.infrastructure.mappers.RouteMapper;
import com.crowdwatch.barm.infrastructure.mappers.StopMapper;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.response.BusResponse;
import com.crowdwatch.barm.interfaces.resources.response.RouteResponse;
import com.crowdwatch.barm.interfaces.resources.response.StopResponse;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response.Status;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Transactional
@Slf4j
public class RouteServiceImpl implements RouteService {
    @Inject
    @RestClient
    private IaamClient iaamClient;
    @Inject
    private RouteRepository routeRepository;
    @Inject
    private BusRepository busRepository;
    @Inject
    private StopRepository stopRepository;

    @Transactional
    @Override
    public Result<Route> addNewRoute(
        Route route,
        String organizationCode
    ) {
        log.info("-----------------[INI] Creating new route--------------");
        boolean isValidOrganizationCode = iaamClient.validateOrganizationCode(
            organizationCode
        );
        if(!isValidOrganizationCode) {
            return Result
                .<Route>builder()
                .message("Organization with code " + organizationCode + " is not valid")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        String routeName = route.getName();
        boolean routeWithSameNameAlreadyExists = routeRepository.existsRouteWithName(
            routeName
        );
        if(routeWithSameNameAlreadyExists) {
            return Result
                .<Route>builder()
                .message("Route with name " + routeName + " already exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        // TODO: Validate center control operator code
        route.setOrganizationCode(organizationCode);
        routeRepository.persist(route);
        return Result
            .<Route>builder()
            .data(route)
            .build();
    }

    @Override
    public Result<List<Route>> getRoutesByOrganizationCode(String organizationCode) {
        boolean isValidOrganizationCode = iaamClient.validateOrganizationCode(organizationCode);
        if(!isValidOrganizationCode) {
            return Result
                .<List<Route>>builder()
                .message("Organization with code is not valid")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        List<Route> routes = routeRepository.findAllRoutesByOrganizationCode(organizationCode);
        return Result
            .<List<Route>>builder()
            .data(routes)
            .build();
    }

    @Transactional
    @Override
    public Result<Route> updateRouteInformation(Route route, String routeCode) {
        Optional<Route> existingRouteResult = routeRepository.findRouteByCode(routeCode);
        if(!existingRouteResult.isPresent()) {
            return Result
                .<Route>builder()
                .message("Route with code " + routeCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Route existingRoute = existingRouteResult.get();
        // TODO: Validate center control operator code
        existingRoute.updateRouteData(route);
        routeRepository.persist(existingRoute);
        return Result
            .<Route>builder()
            .data(existingRoute)
            .build();
    }

    @Transactional
    @Override
    public Result<String> deleteRouteByCode(String routeCode) {
        boolean routeExists = routeRepository.existsRouteWithCode(routeCode);
        if(!routeExists) {
            return Result
                .<String>builder()
                .message("Route with code " + routeCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        stopRepository.deleteStopsByRouteCode(routeCode);
        busRepository.unassignBusesFromRoute(routeCode);
        routeRepository.deleteRouteByCode(routeCode);
        return Result
            .<String>builder()
            .data("Route with code " + routeCode + " was successfully deleted")
            .build();
    }

    @Transactional
    @Override
    public Result<RouteResponse> getRouteDataByCode(String routeCode) {
        Optional<Route> route = routeRepository.findRouteByCode(routeCode);
        if(!route.isPresent()) {
            return Result
                .<RouteResponse>builder()
                .message("Route with code " + routeCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        RouteResponse routeResponse = RouteMapper.mapFromRouteDataToRouteResponse(
            route.get()
        );
        List<BusResponse> buses = BusMapper.mapListFromBusToBusResponse(
            busRepository.findAllByRouteCode(routeCode)
        );
        List<StopResponse> stops = StopMapper.mapListFromStopToStopResponse(
            stopRepository.findAllStopByRouteCode(routeCode)
        );
        routeResponse.setBusesAssigned(buses);
        routeResponse.setStops(stops);
        return Result
            .<RouteResponse>builder()
            .data(routeResponse)
            .build();
    }

    @Override
    public Result<Route> getRouteDataOnlyByCode(String routeCode) {
        Optional<Route> routeSearch = routeRepository.findRouteByCode(routeCode);
        if(routeSearch.isEmpty()) {
            return Result
                .<Route>builder()
                .message("Route with code " + routeCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Route route = routeSearch.get();
        boolean hasNotOperatorAssigned = isNull(route.getCenterControlOperatorCode());
        if(hasNotOperatorAssigned) {
            return Result
                .<Route>builder()
                .message("Route with code " + routeCode + " must have an operator assigned")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        return Result
            .<Route>builder()
            .data(route)
            .build();
    }
    
}
