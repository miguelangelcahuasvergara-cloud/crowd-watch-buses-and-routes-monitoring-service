package com.crowdwatch.barm.application;

import java.util.List;
import java.util.Optional;
import static java.util.Objects.nonNull;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.crowdwatch.barm.domain.models.entities.Bus;
import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.domain.repositories.BusDriverRepository;
import com.crowdwatch.barm.domain.repositories.BusRepository;
import com.crowdwatch.barm.domain.repositories.RouteRepository;
import com.crowdwatch.barm.domain.services.BusService;
import com.crowdwatch.barm.infrastructure.clients.IaamClient;
import com.crowdwatch.barm.interfaces.resources.Result;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response.Status;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class BusServiceImpl implements BusService {
    @Inject
    private BusRepository busRepository;
    @Inject
    private BusDriverRepository busDriverRepository;
    @Inject
    private RouteRepository routeRepository;
    @Inject
    @RestClient
    private IaamClient iaamClient;

    @Transactional
    @Override
    public Result<Bus> registerBus(Bus bus, String organizationCode) {
        boolean isValidOrganizationCode = iaamClient.validateOrganizationCode(organizationCode);
        if(!isValidOrganizationCode) {
            return Result
                .<Bus>builder()
                .message("Organization with code " + organizationCode + " is not valid")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        bus.setOrganizationCode(organizationCode);
        busRepository.persist(bus);
        return Result
            .<Bus>builder()
            .data(bus)
            .build();
    }

    @Transactional
    @Override
    public Result<Bus> associateBusToRoute(String busCode, String routeCode) {
        Optional<Bus> existingBusResult = busRepository.getBusByCode(busCode);
        Optional<Route> existingRouteResult = routeRepository.findRouteByCode(routeCode);
        if(!existingBusResult.isPresent()) {
            return Result
                .<Bus>builder()
                .message("Bus with code " + busCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        if(!existingBusResult.isPresent()) {
            return Result
                .<Bus>builder()
                .message("Route with code " + routeCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Bus existingBus = existingBusResult.get();
        Route existingRoute = existingRouteResult.get();
        existingBus.setAssignedRoute(existingRoute);
        busRepository.flush();
        return Result
            .<Bus>builder()
            .data(existingBus)
            .build();
    }

    @Override
    public Result<List<Bus>> getBusesByOrganizationCode(String organizationCode) {
        List<Bus> buses = busRepository.findAllByOrganizationCode(organizationCode);
        return Result.<List<Bus>>builder()
            .data(buses)
            .build();
    }

    @Override
    public Result<Bus> getBusByCode(String busCode) {
        Optional<Bus> existingBusResult = busRepository.getBusByCode(busCode);
        if(existingBusResult.isEmpty()) {
            return Result
                .<Bus>builder()
                .message("Bus with code " + busCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        return Result
            .<Bus>builder()
            .data(existingBusResult.get())
            .build();
    }

    @Transactional
    @Override
    public Result<Bus> updateBusByCode(Bus bus, String busCode) {
        Optional<Bus> existingBusResult = busRepository.getBusByCode(busCode);
        if(existingBusResult.isEmpty()) {
            return Result
                .<Bus>builder()
                .message("Bus with code " + busCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Bus existingBus = existingBusResult.get();
        existingBus.updateBusData(bus);
        busRepository.saveBus(existingBus);
        return Result
            .<Bus>builder()
            .data(existingBus)
            .build();
    }

    @Transactional
    @Override
    public Result<String> deleteBusByCode(String busCode) {
        Optional<Bus> existingBusResult = busRepository.getBusByCode(busCode);
        if(existingBusResult.isEmpty()) {
            return Result
                .<String>builder()
                .message("Bus with code " + busCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Bus existingBus = existingBusResult.get();
        boolean hasDriverAssigned = nonNull(existingBus.getAssignedBusDriver());
        if(hasDriverAssigned) {
            BusDriver assignedBusDriver = existingBus.getAssignedBusDriver();
            assignedBusDriver.setAssignedBus(null);
            busDriverRepository.saveBusDriver(assignedBusDriver);
        }
        existingBus.setAssignedBusDriver(null);
        busRepository.deleteBus(existingBus);
        return Result
            .<String>builder()
            .data("Bus with code " + busCode + " was deleted successfully")
            .build();
    }
}
