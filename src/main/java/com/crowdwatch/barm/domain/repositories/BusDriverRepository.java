package com.crowdwatch.barm.domain.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.barm.domain.models.entities.BusDriver;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

public interface BusDriverRepository extends PanacheRepository<BusDriver> {
    void saveBusDriver(BusDriver busDriver);
    List<BusDriver> findAllBusDriversByRouteCode(String routeCode);
    Optional<BusDriver> getBusDriverByCode(String busDriverCode);
    List<BusDriver> findAllBusDriversByOrganizationCode(String organizationCode);
    List<BusDriver> findAllBusDriversWithoutAssignedBusByOrganizationCode(String organizationCode);
    void deleteBusDriver(BusDriver existingBusDriver);
    void unassignDriverFromBusById(Long busId);
}
