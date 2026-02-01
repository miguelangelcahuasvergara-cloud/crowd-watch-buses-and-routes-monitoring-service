package com.crowdwatch.barm.domain.services;

import com.crowdwatch.barm.domain.models.entities.BusDriver;
import com.crowdwatch.barm.interfaces.resources.Result;
import com.crowdwatch.barm.interfaces.resources.response.GetBusDriverResponse;

import java.util.List;

public interface BusDriverService {
    Result<BusDriver> registerBusDriver(BusDriver busDriver, String organizationCode);
    Result<BusDriver> associateBusDriverToBus(String busDriverCode, String busCode);
    Result<BusDriver> updateBusDriverData(BusDriver busDriver, String busDriverCode, String busDriverNewPassword);
    Result<List<BusDriver>> getDriversByRoute(String routeCode);
    Result<GetBusDriverResponse> getBusDriverByCodeForAuth(String code);
    Result<List<BusDriver>> getDriversByOrganizationCode(String organizationCode);
    Result<String> deassociateBusDriverFromBus(String busDriverCode);
    Result<List<BusDriver>> getDriversWithoutAssignedBus(String organizationCode);
    Result<String> deleteBusDriverByCode(String busDriverCode);
}
