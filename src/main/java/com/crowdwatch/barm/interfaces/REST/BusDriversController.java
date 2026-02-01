package com.crowdwatch.barm.interfaces.REST;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.domain.services.BusDriverService;
import com.crowdwatch.barm.infrastructure.mappers.BusDriverMapper;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.request.BusDriverRequest;
import com.crowdwatch.barm.interfaces.resources.response.GetBusDriverResponse;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/crowd-watch/barm/routes")
public class BusDriversController {
    private final BusDriverService busDriverService;
    @Inject
    public BusDriversController(BusDriverService busDriverService) {
        this.busDriverService = busDriverService;
    }

    @POST
    @Path("/buses/bus-drivers")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerBusDriver(
        @Valid BusDriverRequest request,
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<BusDriver> result = busDriverService.registerBusDriver(
            BusDriverMapper.mapFromBusDriverRequestToBusDriver(request),
            organizationCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusDriverMapper::mapFromBusDriverToBusDriverResponse))
            .build();
    }

    @PATCH
    @Path("/buses/{busCode}/bus-drivers/{busDriverCode}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response associateBusDriverToBus(
        @PathParam("busCode") String busCode,
        @PathParam("busDriverCode") String busDriverCode
    ) {
        Result<BusDriver> result = busDriverService.associateBusDriverToBus(
            busDriverCode,
            busCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusDriverMapper::mapFromBusDriverToBusDriverResponse))
            .build();
    }

    @PATCH
    @Path("/buses/bus-drivers/{busDriverCode}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response deassociateBusDriverFromBus(
        @PathParam("busDriverCode") String busDriverCode
    ) {
        Result<String> result = busDriverService.deassociateBusDriverFromBus(busDriverCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }

    @PATCH
    @Path("/buses/bus-drivers/{busDriverCode}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response updateBusDriverInformation(
        @Valid BusDriverRequest request,
        @PathParam("busDriverCode") String busDriverCode
    ) {
        Result<BusDriver> result = busDriverService.updateBusDriverData(
            BusDriverMapper.mapFromBusDriverRequestToBusDriver(request),
            busDriverCode,
            request.password()
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusDriverMapper::mapFromBusDriverToBusDriverResponse))
            .build();
    }

    @GET
    @Path("/{routeCode}/buses/bus-drivers")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusDriverByRouteCode(
        @PathParam("routeCode") String routeCode
    ) {
        Result<List<BusDriver>> result = busDriverService.getDriversByRoute(routeCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusDriverMapper::mapListFromBusToBusDriverResponse))
            .build();
    }
    
    @GET
    @Path("/buses/bus-drivers/auth/{busDriverCode}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBusDriverByCodeForAuth(
        @PathParam("busDriverCode") String busDriverCode
    ) {
        Result<GetBusDriverResponse> result = busDriverService
            .getBusDriverByCodeForAuth(busDriverCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }

    @GET
    @Path("/buses/bus-drivers")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusDriversByOrganizationCode(
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<List<BusDriver>> result = busDriverService.getDriversByOrganizationCode(organizationCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusDriverMapper::mapListFromBusToBusDriverResponse))
            .build();
    }

    @GET
    @Path("/buses/bus-drivers/without-assigned-bus")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusDriversWithoutAssignedBusByOrganizationCode(
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<List<BusDriver>> result = busDriverService.getDriversWithoutAssignedBus(organizationCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusDriverMapper::mapListFromBusToBusDriverResponse))
            .build();
    }

    @DELETE
    @Path("/buses/bus-drivers/{busDriverCode}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response deleteBusDriverByCode(
        @PathParam("busDriverCode") String busDriverCode
    ) {
        Result<String> result = busDriverService.deleteBusDriverByCode(busDriverCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }
}
