package com.crowdwatch.barm.interfaces.REST;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Route;
import com.crowdwatch.barm.domain.services.RouteService;
import com.crowdwatch.barm.infrastructure.mappers.RouteMapper;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.request.RouteRequest;
import com.crowdwatch.barm.interfaces.resources.response.RouteResponse;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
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
public class RoutesController {
    private final RouteService routeService;
    @Inject
    public RoutesController(RouteService routeService){
        this.routeService = routeService;
    }

    @POST
    @Path("")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response registerNewRoute(
        @Valid RouteRequest request,
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<Route> result = routeService.addNewRoute(
            RouteMapper.mapFromRouteRequestToRoute(request),
            organizationCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(RouteMapper::mapFromRouteDataToRouteResponse))
            .build();
    }

    @GET
    @Path("")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getAllRoutesByOrganization(
        @QueryParam("organizationCode") String organizationCode
    ) {
        Result<List<Route>> result = routeService.getRoutesByOrganizationCode(organizationCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(RouteMapper::mapListFromRouteDataToRouteResponse))
            .build();
    }
    
    @PATCH
    @Path("/{code}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response updateRouteData(
        @Valid RouteRequest request,
        @PathParam("code") String routeCode
    ) {
        Result<Route> result = routeService.updateRouteInformation(
            RouteMapper.mapFromRouteRequestToRoute(request),
            routeCode
        );
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(RouteMapper::mapFromRouteDataToRouteResponse))
            .build();
    }

    @DELETE
    @Path("/{code}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager" })
    public Response deleteRoute(
        @PathParam("code") String routeCode
    ) {
        Result<String> result = routeService.deleteRouteByCode(routeCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }

    @Transactional
    @GET
    @Path("/{code}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed(value = { "Admin", "Transport Manager", "Control center operator" })
    public Response getRouteByCode(
        @PathParam("code") String routeCode
    ) throws Exception {
        Result<RouteResponse> result = routeService.getRouteDataByCode(routeCode); 
        return Response
            .status(result.getHttpStatus())
            .entity(result)
            .build();
    }

    @GET
    @Path("/{code}/data-only")
    @Produces(MediaType.APPLICATION_JSON)
    @PermitAll // TODO: Corregir después
    public Response getRouteDataOnlyByCode(
        @PathParam("code") String routeCode
    ) {
        Result<Route> result = routeService.getRouteDataOnlyByCode(routeCode);
        return Response
            .status(result.getHttpStatus())
            .entity(result.map(RouteMapper::mapFromRouteDataToRouteResponse))
            .build();
    }
}
