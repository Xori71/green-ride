package com.hua.greenride.core.port;

import com.hua.greenride.core.port.model.CreateRideRequest;
import com.hua.greenride.core.port.model.CreateRideResult;
import com.hua.greenride.core.port.model.RideView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RidePort {
    CreateRideResult createRide(long driverId, CreateRideRequest request);
    Page<RideView> getAvailableRides(Pageable pageable);
    Page<RideView> getDriverRides(long driverId, Pageable pageable);
}
