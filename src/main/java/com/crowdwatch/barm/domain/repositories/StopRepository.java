package com.crowdwatch.barm.domain.repositories;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Stop;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

public interface StopRepository extends PanacheRepository<Stop> {
    void saveStops(List<Stop> stops);
    void deleteStopsByRouteCode(String routeCode);
    List<Stop> findAllStopByRouteCode(String routeCode);
}
