package com.crowdwatch.barm.domain.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.Bus;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

public interface BusRepository extends PanacheRepository<Bus> {
    void saveBus(Bus bus);
    List<Bus> findAllByRouteCode(String routeCode);
    Optional<Bus> getBusByCode(String busCode);
    List<Bus> findAllRoutes();
    List<Bus> findAllByOrganizationCode(String organizationCode);
    void deleteBus(Bus existingBus);
    void unassignBusesFromRoute(String routeCode);
}
