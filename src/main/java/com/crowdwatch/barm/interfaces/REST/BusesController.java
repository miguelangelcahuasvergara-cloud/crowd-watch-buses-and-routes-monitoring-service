package com.crowdwatch.barm.interfaces.REST;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Bus;
import com.crowdwatch.barm.domain.services.BusService;
import com.crowdwatch.barm.infrastructure.mappers.BusMapper;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.request.BusRequest;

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
public class BusesController {
    private final BusService busService;

    @Inject
    public BusesController(BusService busService) {
        this.busService = busService;
    }

    @POST
    @Path("/buses")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response registerNewBus(
        @Valid BusRequest busRequest,
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<Bus> result = busService.registerBus(
            BusMapper.mapFromBusRequestToBus(busRequest),
            organizationCode
        );
        return Response
                .status(result.getHttpStatus())
                .entity(result.map(BusMapper::mapFromBusToBusResponse))
                .build();
    }

    @PATCH
    @Path("/buses/{busCode}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response updateBus(
        @Valid BusRequest busRequest,
        @PathParam("busCode") String busCode
    ) {
        Result<Bus> result = busService.updateBusByCode(
            BusMapper.mapFromBusRequestToBus(busRequest),
            busCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusMapper::mapFromBusToBusResponse))
            .build();
    }

    @POST
    @Path("/{routeCode}/buses/{busCode}/associate")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response associateBusToRoute(
        @PathParam("routeCode") String routeCode,
        @PathParam("busCode") String busCode
    ) {
        Result<Bus> result = busService.associateBusToRoute(busCode, routeCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusMapper::mapFromBusToBusResponse))
            .build();
    }

    @GET
    @Path("/buses")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusesByOrganization(
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<List<Bus>> result = busService.getBusesByOrganizationCode(organizationCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(BusMapper::mapListFromBusToBusResponse))
            .build();
    }

    @GET
    @Path("/buses/{busCode}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusDatabyCode(
        @PathParam("busCode") String busCode
    ) {
        Result<Bus> result = busService.getBusByCode(busCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(bus -> BusMapper.mapAllBusDataToBusResponse(bus, true)))
            .build();
    }

    @DELETE
    @Path("/buses/{busCode}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response deleteBusByCode(
        @PathParam("busCode") String busCode
    ) {
        Result<String> result = busService.deleteBusByCode(busCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }

}
