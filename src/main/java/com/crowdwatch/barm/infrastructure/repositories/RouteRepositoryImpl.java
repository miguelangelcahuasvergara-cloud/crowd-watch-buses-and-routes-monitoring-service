package com.crowdwatch.barm.infrastructure.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.domain.repositories.RouteRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class RouteRepositoryImpl implements RouteRepository {

    @Override
    public void saveRoute(Route route) {
        persistAndFlush(route);
    }

    @Override
    public List<Route> findAllRoutesByOrganizationCode(String organizationCode) {
        return list("organizationCode", organizationCode);
    }

    @Override
    public void deleteRouteByCode(String routeCode) {
        delete("code = ?1", routeCode);
    }

    @Transactional
    @Override
    public Optional<Route> findRouteByCode(String routeCode) {
        return find("code", routeCode).singleResultOptional();
    }

    @Override
    public boolean existsRouteWithCode(String routeCode) {
        return count("code", routeCode) == 1;
    }

    @Override
    public boolean existsRouteWithName(String routeName) {
        return count("name", routeName) == 1;
    }
}
