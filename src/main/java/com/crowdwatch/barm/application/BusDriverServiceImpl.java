package com.crowdwatch.barm.application;

import java.util.List;
import java.util.Optional;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.crowdwatch.barm.domain.models.entities.Bus;
import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.domain.repositories.BusDriverRepository;
import com.crowdwatch.barm.domain.repositories.BusRepository;
import com.crowdwatch.barm.domain.services.BusDriverService;
import com.crowdwatch.barm.infrastructure.clients.IaamClient;
import com.crowdwatch.barm.infrastructure.clients.IaamClient.UpdateUserDataRequest;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.response.GetBusDriverResponse;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response.Status;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApplicationScoped
public class BusDriverServiceImpl implements BusDriverService {
    @Inject
    private BusDriverRepository busDriverRepository;
    @Inject
    private BusRepository busRepository;
    @Inject
    @RestClient
    private IaamClient iaamClient;

    /**
     * Este endpoint es utilizado por iaaam por eso no
     * es necesario validar el código de organización
     */
    @Transactional
    @Override
    public Result<BusDriver> registerBusDriver(
        BusDriver busDriver,
        String organizationCode
    ) {
        busDriver.setOrganizationCode(organizationCode);
        busDriverRepository.saveBusDriver(busDriver);
        return Result
            .<BusDriver>builder()
            .data(busDriver)
            .build();
    }

    @Transactional
    @Override
    public Result<BusDriver> associateBusDriverToBus(String busDriverCode, String busCode) {
        Optional<BusDriver> existingBusDriverResult = busDriverRepository.getBusDriverByCode(busDriverCode);
        if(!existingBusDriverResult.isPresent()) {
            return Result
                .<BusDriver>builder()
                .message("Bus driver with code " + busDriverCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Optional<Bus> existingBusResult = busRepository.getBusByCode(busCode);
        if(!existingBusResult.isPresent()) {
            return Result
                .<BusDriver>builder()
                .message("Bus with code " + busCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        BusDriver existingBusDriver = existingBusDriverResult.get();
        Bus existingBus = existingBusResult.get();
        boolean existingBusHasDriverAssignedAlready = nonNull(existingBus.getAssignedBusDriver());
        if(existingBusHasDriverAssignedAlready) {
            return Result
                .<BusDriver>builder()
                .message("Bus with code " + busCode + " has a driver assigned already")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        existingBusDriver.setAssignedBus(existingBusResult.get());
        busDriverRepository.saveBusDriver(existingBusDriver);
        return Result
            .<BusDriver>builder()
            .data(existingBusDriver)
            .build();
    }

    @Transactional
    @Override
    public Result<BusDriver> updateBusDriverData(
        BusDriver busDriver,
        String busDriverCode,
        String busDriverNewPassword
    ) {
        Optional<BusDriver> existingBusDriverResult = busDriverRepository.getBusDriverByCode(busDriverCode);
        if(!existingBusDriverResult.isPresent()) {
            return Result
                .<BusDriver>builder()
                .message("Bus driver with code " + busDriverCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        BusDriver existingBusDriver = existingBusDriverResult.get();
        existingBusDriver.updateBusDriverData(busDriver);
        existingBusDriver.setPassword(busDriverNewPassword);
        var response = iaamClient.updateUser(
            UpdateUserDataRequest.createFromBusDriver(existingBusDriver),
            busDriverCode
        );
        if(!response.getStatusInfo().toEnum().equals(Status.OK)) {
            return Result
                .<BusDriver>builder()
                .message("Something happened while sending bus driver changes to iaam")
                .httpStatus(Status.CONFLICT)
                .build();
        }
        busDriverRepository.persist(existingBusDriver);
        return Result
            .<BusDriver>builder()
            .data(existingBusDriver)
            .build();
    }

    @Override
    public Result<List<BusDriver>> getDriversByRoute(String routeCode) {
        List<BusDriver> drivers = busDriverRepository.findAllBusDriversByRouteCode(routeCode);
        return Result
            .<List<BusDriver>>builder()
            .data(drivers)
            .build();
    }

    @Override
    public Result<GetBusDriverResponse> getBusDriverByCodeForAuth(String code) {
        Optional<BusDriver> existingBusDriver = busDriverRepository.getBusDriverByCode(code);
        if(!existingBusDriver.isPresent()) {
            return Result
                .<GetBusDriverResponse>builder()
                .message("Bus driver with code " + code + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        BusDriver busDriver = existingBusDriver.get();
        Optional<Bus> assignedBus = Optional.ofNullable(busDriver.getAssignedBus());
        if(assignedBus.isEmpty()) {
            return Result
                .<GetBusDriverResponse>builder()
                .message("Bus driver must have bus assigned")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        Optional<Route> assignedRoute = Optional.ofNullable(
            assignedBus.get().getAssignedRoute()
        );
        if(assignedRoute.isEmpty()) {
            return Result
                .<GetBusDriverResponse>builder()
                .message("Bus driver must have bus assigned with route assigned")
                .httpStatus(Status.BAD_REQUEST)
                .build(); 
        }
        if(isNull(assignedRoute.get().getCenterControlOperatorCode())) {
            return Result
                .<GetBusDriverResponse>builder()
                .message("Bus driver must have route assigned with center control operator code")
                .httpStatus(Status.BAD_REQUEST)
                .build(); 
        }
        GetBusDriverResponse response = GetBusDriverResponse.builder()
            .code(busDriver.getCode())
            .firstName(busDriver.getFirstName())
            .lastName(busDriver.getLastName())
            .licenseNumber(busDriver.getLicenseNumber())
            .capacity(assignedBus.get().getCapacity())
            .routeCode(assignedRoute.get().getCode())
            .busCode(assignedBus.get().getCode())
            .centerControlOperatorCode(assignedRoute.get().getCenterControlOperatorCode())
            .build();
        return Result
            .<GetBusDriverResponse>builder()
            .data(response)
            .build();
    }

    @Override
    public Result<List<BusDriver>> getDriversByOrganizationCode(
        String organizationCode
    ) {
        List<BusDriver> busDrivers = busDriverRepository
            .findAllBusDriversByOrganizationCode(organizationCode);
        return Result.<List<BusDriver>>builder()
            .data(busDrivers)
            .build();
    }

    @Transactional
    @Override
    public Result<String> deassociateBusDriverFromBus(String busDriverCode) {
        Optional<BusDriver> existingBusDriver = busDriverRepository.getBusDriverByCode(busDriverCode);
        if(!existingBusDriver.isPresent()) {
            return Result
                .<String>builder()
                .message("Bus driver with code " + busDriverCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        BusDriver busDriver = existingBusDriver.get();
        boolean hasNotAssignedBus = isNull(busDriver.getAssignedBus());
        if(hasNotAssignedBus) {
            return Result
                .<String>builder()
                .data("Bus driver with code " + busDriverCode + "was already deassociated from bus sucessfully. Be careful")
                .build();
        }
        Bus assignedBus = busDriver.getAssignedBus();
        assignedBus.setAssignedBusDriver(null);
        busDriver.setAssignedBus(null);
        return Result
            .<String>builder()
            .data("Bus driver with code " + busDriverCode + "was deassociated from bus sucessfully")
            .build();
    }

    @Override
    public Result<List<BusDriver>> getDriversWithoutAssignedBus(String organizationCode) {
        List<BusDriver> availableBusDrivers = busDriverRepository.findAllBusDriversWithoutAssignedBusByOrganizationCode(organizationCode);
        return Result.<List<BusDriver>>builder()
            .data(availableBusDrivers)
            .build();
    }

    @Transactional
    @Override
    public Result<String> deleteBusDriverByCode(String busDriverCode) {
        Optional<BusDriver> existingBusDriverResult = busDriverRepository.getBusDriverByCode(busDriverCode);
        if(!existingBusDriverResult.isPresent()) {
            return Result
                .<String>builder()
                .message("Bus driver with code " + busDriverCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        BusDriver existingBusDriver = existingBusDriverResult.get();
        boolean hasAssignedBus = nonNull(existingBusDriver.getAssignedBus());
        if(hasAssignedBus) {
            Bus assignedBus = existingBusDriver.getAssignedBus();
            assignedBus.setAssignedBusDriver(null);
            busRepository.saveBus(assignedBus);
        }
        existingBusDriver.setAssignedBus(null);
        busDriverRepository.deleteBusDriver(existingBusDriver);
        return Result
            .<String>builder()
            .data("Bus driver with code " + busDriverCode + " was successfully deleted")
            .build();
    }
}
