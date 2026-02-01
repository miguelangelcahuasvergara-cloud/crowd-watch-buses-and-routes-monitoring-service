package com.crowdwatch.barm.infrastructure.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.Bus;
import com.crowdwatch.barm.domain.repositories.BusRepository;

import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BusRepositoryImpl implements BusRepository {

    @Override
    public void saveBus(Bus bus) {
        persist(bus);
    }

    @Override
    public List<Bus> findAllByRouteCode(String routeCode) {
        return list("assignedRoute.code", routeCode);
    }

    @Override
    public Optional<Bus> getBusByCode(String busCode) {
       return find(
        """
        Select b from Bus b
        left join fetch b.assignedBusDriver
        left join fetch b.assignedRoute
        where b.code = :code
        """,
        Parameters.with("code", busCode)
        ).firstResultOptional();
    }

    @Override
    public List<Bus> findAllRoutes() {
        return findAll().list();
    }

    @Override
    public List<Bus> findAllByOrganizationCode(String organizationCode) {
        return list("organizationCode", organizationCode);
    }

    @Override
    public void deleteBus(Bus existingBus) {
        delete(existingBus);
    }

    @Override
    public void unassignBusesFromRoute(String routeCode) {
        update("assignedRoute = null where assignedRoute.code = ?1", routeCode);
    }
}
