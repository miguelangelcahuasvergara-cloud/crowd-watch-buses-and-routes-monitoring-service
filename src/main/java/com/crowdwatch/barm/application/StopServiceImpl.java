package com.crowdwatch.barm.application;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.domain.models.entities.Stop;
import com.crowdwatch.barm.domain.repositories.RouteRepository;
import com.crowdwatch.barm.domain.repositories.StopRepository;
import com.crowdwatch.barm.domain.services.StopService;
import com.crowdwatch.barm.interfaces.resources.Result;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response.Status;

@ApplicationScoped
public class StopServiceImpl implements StopService {
    private final StopRepository stopRepository;
    private final RouteRepository routeRepository;

    public StopServiceImpl(
        StopRepository stopRepository,
        RouteRepository routeRepository
    ) {
        this.stopRepository = stopRepository;
        this.routeRepository = routeRepository;
    }

    @Transactional
    @Override
    public Result<List<Stop>> saveStops(List<Stop> busStops, String routeCode) {
        Optional<Route> existingRoute = routeRepository.findRouteByCode(routeCode);
        if(!existingRoute.isPresent()) {
            return Result
                .<List<Stop>>builder()
                .message("Route with code " + routeCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        stopRepository.deleteStopsByRouteCode(routeCode);
        for(int i = 0; i < busStops.size(); ++i) {
            Stop busStop = busStops.get(i);
            busStop.setAssignedRoute(existingRoute.get());
            busStop.setPosition(i + 1);
        }
        stopRepository.saveStops(busStops);
        return Result
            .<List<Stop>>builder()
            .data(busStops)
            .build();
    }

    @Override
    public Result<List<Stop>> getStopsByRouteCode(String routeCode) {
        List<Stop> stops = stopRepository.findAllStopByRouteCode(routeCode);
        return Result
            .<List<Stop>>builder()
            .data(stops)
            .build();
    }
    
}
