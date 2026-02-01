package com.crowdwatch.barm.infrastructure.repositories;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Stop;
import com.crowdwatch.barm.domain.repositories.StopRepository;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StopRepositoryImpl implements StopRepository {

    @Override
    public void saveStops(List<Stop> stops) {
        persist(stops);
    }

    @Override
    public List<Stop> findAllStopByRouteCode(String routeCode) {
        return list("assignedRoute.code", routeCode);
    }

    @Override
    public void deleteStopsByRouteCode(String routeCode) {
        delete("assignedRoute.code", routeCode);
    }
    
}
