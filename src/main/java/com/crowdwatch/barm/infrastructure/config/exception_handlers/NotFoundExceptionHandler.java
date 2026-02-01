package com.crowdwatch.barm.infrastructure.config.exception_handlers;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

@Provider
@Slf4j
public class NotFoundExceptionHandler implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException exception) {
        log.error("Endpoint was not found: ", exception);
        return Response
            .status(Status.NOT_FOUND)
            .entity("Endpoint was not found")
            .build();
    }
}
