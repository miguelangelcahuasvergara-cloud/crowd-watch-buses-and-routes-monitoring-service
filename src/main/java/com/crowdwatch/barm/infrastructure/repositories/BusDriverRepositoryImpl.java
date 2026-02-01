package com.crowdwatch.barm.infrastructure.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.domain.repositories.BusDriverRepository;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BusDriverRepositoryImpl implements BusDriverRepository {

    @Override
    public void saveBusDriver(BusDriver busDriver) {
        persist(busDriver);
    }

    @Override
    public List<BusDriver> findAllBusDriversByRouteCode(String routeCode) {
        return list("assignedBus.assignedRoute.code", routeCode);
    }

    @Override
    public Optional<BusDriver> getBusDriverByCode(String busDriverCode) {
        return find(
            """
            Select bd from BusDriver bd
            left join fetch bd.assignedBus b
            left join fetch b.assignedRoute r
            where bd.code = ?1
            """,
        busDriverCode
        ).firstResultOptional();
    }

    @Override
    public List<BusDriver> findAllBusDriversByOrganizationCode(String organizationCode) {
        return list(
            """
            Select bd from BusDriver bd
            left join fetch bd.assignedBus b
            left join fetch b.assignedRoute r
            where bd.organizationCode = ?1
            """,
            organizationCode
        );
    }

    @Override
    public List<BusDriver> findAllBusDriversWithoutAssignedBusByOrganizationCode(String organizationCode) {
        return list(
            """
            Select bd from BusDriver bd
            left join fetch bd.assignedBus b
            left join fetch b.assignedRoute r
            where bd.organizationCode = ?1 and b is null
            """,
            organizationCode
        );
    }

    @Override
    public void deleteBusDriver(BusDriver existingBusDriver) {
        delete(existingBusDriver);
    }

    @Override
    public void unassignDriverFromBusById(Long busId) {
        update("assignedBus = null where id = ?1", busId);
    }
    
}
