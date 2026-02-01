package com.crowdwatch.barm.interfaces.REST;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Stop;
import com.crowdwatch.barm.domain.services.StopService;
import com.crowdwatch.barm.infrastructure.mappers.StopMapper;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.request.SaveBusStopsRequest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/crowd-watch/barm/routes")
public class StopsController {
    private final StopService stopService;
    @Inject
    public StopsController(StopService stopService) {
        this.stopService = stopService;
    }

    @POST
    @Path("/{routeCode}/stops")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response saveBusStops(
        @Valid SaveBusStopsRequest request,
        @PathParam("routeCode") String routeCode
    ) {
        Result<List<Stop>> result = stopService.saveStops(
            StopMapper.mapListFromStopRequestToStop(request.busStops()),
            routeCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(StopMapper::mapListFromStopToStopResponse))
            .build();
    }

    @GET
    @Path("/{routeCode}/stops")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getBusStops(
        @PathParam("routeCode") String routeCode
    ) {
        Result<List<Stop>> result = stopService.getStopsByRouteCode(routeCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(StopMapper::mapListFromStopToStopResponse))
            .build();
    }
}
