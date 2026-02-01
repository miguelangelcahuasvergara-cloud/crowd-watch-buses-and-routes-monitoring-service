package com.crowdwatch.barm.infrastructure.mappers;

import static java.util.Objects.nonNull;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.interfaces.resources.request.BusDriverRequest;
import com.crowdwatch.barm.interfaces.resources.response.BusDriverResponse;
import com.crowdwatch.barm.interfaces.resources.response.BusResponse;

public abstract class BusDriverMapper {
    public static BusDriver mapFromBusDriverRequestToBusDriver(
        BusDriverRequest request
    ) {
        return BusDriver
            .builder()
            .code(request.code())
            .firstName(request.firstName())
            .lastName(request.lastName())
            .licenseNumber(request.licenseNumber())
            .build();
    }

    public static BusDriverResponse mapFromBusDriverToBusDriverResponse(
        BusDriver busDriver
    ) {
        BusResponse busResponse = null;
        if(nonNull(busDriver.getAssignedBus())) {
            busResponse = BusMapper.mapAllBusDataToBusResponse(
                busDriver.getAssignedBus(),
                false
            );
        }
        return BusDriverResponse
            .builder()
            .code(busDriver.getCode())
            .firstName(busDriver.getFirstName())
            .lastName(busDriver.getLastName())
            .licenseNumber(busDriver.getLicenseNumber())
            .assignedBus(busResponse)
            .build();
    }

    public static List<BusDriverResponse> mapListFromBusToBusDriverResponse(
        List<BusDriver> busDriver
    ) {
        return busDriver.stream()
            .map(BusDriverMapper::mapFromBusDriverToBusDriverResponse)
            .toList();
    }
}
