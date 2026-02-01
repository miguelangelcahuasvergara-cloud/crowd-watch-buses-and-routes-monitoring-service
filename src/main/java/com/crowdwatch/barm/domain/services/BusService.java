package com.crowdwatch.barm.domain.services;

import java.util.List;

import com.crowdwatch.barm.domain.models.entities.Bus;
import com.crowdwatch.barm.interfaces.resources.Result;

public interface BusService {
    Result<Bus> registerBus(Bus bus, String organizationCode);
    Result<Bus> associateBusToRoute(String busCode, String routeCode);
    Result<List<Bus>> getBusesByOrganizationCode(String organizationCode);
    Result<Bus> getBusByCode(String busCode);
    Result<Bus> updateBusByCode(Bus bus, String busCode);
    Result<String> deleteBusByCode(String busCode);
}
