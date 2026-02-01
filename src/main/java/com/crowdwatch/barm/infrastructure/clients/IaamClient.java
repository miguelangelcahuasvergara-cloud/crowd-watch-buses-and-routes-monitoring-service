package com.crowdwatch.barm.infrastructure.clients;

import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.infrastructure.config.factories.CustomClientHeadersFactory;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/crowd-watch/identity-and-access-management-service")
@RegisterRestClient
@RegisterClientHeaders(CustomClientHeadersFactory.class)
public interface IaamClient {
    @GET
    @Path("/organizations/{code}/validate")
    @Produces(MediaType.APPLICATION_JSON)
    boolean validateOrganizationCode(
        @PathParam("code") String organizationCode
    );
    @GET
    @Path("/users/{code}/validate")
    @Produces(MediaType.APPLICATION_JSON)
    boolean validateUser(
        @PathParam("code") String userCode,
        @QueryParam("role") String userRole
    );

    @PATCH
    @Path("/organizations/users/{userCode}")
    @RolesAllowed(value = { "Transport Manager", "Admin", "Control center operator"})
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateUser(
        @Valid UpdateUserDataRequest request,
        @PathParam("userCode") String userCode
    );

    static final class UserRole {
        public static final String ADMIN = "Admin";
        public static final String TRANSPORT_MANAGER = "Transport Manager";
        public static final String CENTER_CONTROL_OPERATOR = "Center Control Operator";
        public static final String BUS_DRIVER = "Bus Driver";
    };

    public static record UpdateUserDataRequest(
        String firstName,
        String lastName,
        String password
    ) {
        public static UpdateUserDataRequest createFromBusDriver(
            BusDriver busDriver
        ) {
            return new UpdateUserDataRequest(
                busDriver.getFirstName(),
                busDriver.getLastName(),
                busDriver.getPassword()
            );
        }
    }
}
