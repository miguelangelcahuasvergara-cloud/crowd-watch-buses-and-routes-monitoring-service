package com.crowdwatch.barm.infrastructure.mappers;

import static java.util.Objects.nonNull;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Bus;
import com.crowdwatch.barm.domain.models.enums.BusStatus;
import com.crowdwatch.barm.interfaces.resources.request.BusRequest;
import com.crowdwatch.barm.interfaces.resources.response.BusDriverResponse;
import com.crowdwatch.barm.interfaces.resources.response.BusResponse;
import com.crowdwatch.barm.interfaces.resources.response.RouteResponse;

public abstract class BusMapper {
    public static BusResponse mapFromBusToBusResponse(Bus bus) {
        return BusResponse
            .builder()
            .code(bus.getCode())
            .licencePlate(bus.getLicencePlate())
            .capacity(bus.getCapacity())
            .status(bus.getStatus().toString())
            .build();
    }

    public static Bus mapFromBusRequestToBus(BusRequest request) {
        return Bus
            .builder()
            .licencePlate(request.licencePlate())
            .capacity(request.capacity())
            .status(BusStatus.fromName(request.status()))
            .build();
    }

    public static BusResponse mapAllBusDataToBusResponse(
        Bus bus,
        boolean mapBusDriver
    ) {
        RouteResponse routeResponse = null;
        BusDriverResponse busDriverResponse = null;
        if(nonNull(bus.getAssignedRoute())) {
            routeResponse = RouteMapper.mapFromRouteDataToRouteResponse(
                bus.getAssignedRoute()
            );
        }
        if(mapBusDriver && nonNull(bus.getAssignedBusDriver())) {
            busDriverResponse = BusDriverMapper.mapFromBusDriverToBusDriverResponse(
                bus.getAssignedBusDriver()
            );
        }
        return BusResponse
            .builder()
            .code(bus.getCode())
            .licencePlate(bus.getLicencePlate())
            .capacity(bus.getCapacity())
            .route(routeResponse)
            .busDriver(busDriverResponse)
            .status(bus.getStatus().toString())
            .organizationCode(bus.getOrganizationCode())
            .build();
    }

    public static List<BusResponse> mapListFromBusToBusResponse(
        List<Bus> buses
    ) {
        return buses.stream().map(bus -> BusMapper.mapAllBusDataToBusResponse(bus, true)).toList();
    }
}
