package com.crowdwatch.barm.interfaces.resources.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
@JsonInclude(Include.NON_EMPTY)
public class RouteResponse{
    private String code;
    private String name;
    private String description;
    private List<StopResponse> stops;
    private List<BusResponse> busesAssigned;
    private String organizationCode;
    private String centerControlOperatorCode;
}
