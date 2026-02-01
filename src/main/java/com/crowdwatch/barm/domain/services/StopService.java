package com.crowdwatch.barm.domain.services;

import com.crowdwatch.barm.domain.models.entities.Stop;
import com.crowdwatch.barm.interfaces.resources.Result;
import java.util.List;

public interface StopService {
    Result<List<Stop>> saveStops(List<Stop> busStops, String routeCode);
    Result<List<Stop>> getStopsByRouteCode(String routeCode);
}
