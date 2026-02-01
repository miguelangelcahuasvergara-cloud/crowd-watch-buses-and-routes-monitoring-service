package com.crowdwatch.barm.domain.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.Route;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

public interface RouteRepository extends PanacheRepository<Route> {
    void saveRoute(Route route);
    List<Route> findAllRoutesByOrganizationCode(String organizationCode);
    void deleteRouteByCode(String routeCode);
    Optional<Route> findRouteByCode(String routeCode);
    boolean existsRouteWithCode(String routeCode);
    boolean existsRouteWithName(String routeName);
}