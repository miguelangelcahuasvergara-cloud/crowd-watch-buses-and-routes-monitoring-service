package com.crowdwatch.barm.infrastructure.config.factories;

import org.apache.http.HttpHeaders;
import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@ApplicationScoped
@Slf4j
public class CustomClientHeadersFactory implements ClientHeadersFactory {

    @Override
    public MultivaluedMap<String, String> update(MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        Optional<String> authHeader = Optional.ofNullable(
            incomingHeaders.getFirst(HttpHeaders.AUTHORIZATION)
        );
        log.info("Auth header: {}", authHeader);
        if(!authHeader.isPresent()) {
            log.error("Inbound request has not Authorization header");
            return clientOutgoingHeaders;
        }
        String bearerToken = authHeader.get();
        log.info("Inboud bearer token: {}", bearerToken);
        if(!bearerToken.startsWith("Bearer ")) {
            log.error("Inbound request has not bearer token");
            return clientOutgoingHeaders;
        }
        log.info("Bearer token added to outgoing request");
        clientOutgoingHeaders.add(HttpHeaders.AUTHORIZATION, bearerToken);
        return clientOutgoingHeaders;
    }
    
}
