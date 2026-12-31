package com.hua.greenride.web.api;

import com.hua.greenride.core.port.RidePort;
import com.hua.greenride.core.port.model.CreateRideError;
import com.hua.greenride.core.port.model.CreateRideRequest;
import com.hua.greenride.core.port.model.CreateRideResult;
import com.hua.greenride.core.port.model.RideView;
import com.hua.greenride.web.api.model.ApiError;
import com.hua.greenride.web.api.model.RidePageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rides")
public class RideApiController {
    private final int MAX_PAGE_SIZE = 50;
    private final RidePort ridePort;

    public RideApiController(final RidePort ridePort){
        if(ridePort == null){
            throw new NullPointerException();
        }

        this.ridePort = ridePort;
    }

    @PostMapping
    public ResponseEntity<?> createRide(@AuthenticationPrincipal Jwt token, @RequestBody CreateRideRequest request){
        long driverId = Long.parseLong(token.getSubject());
        CreateRideResult result = ridePort.createRide(driverId, request);

        if(result.created()){ // Success path //
            return ResponseEntity.status(HttpStatus.CREATED).body(result.rideView());
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;
        if(result.error() == CreateRideError.NOT_ALLOWED){
            status = HttpStatus.FORBIDDEN;
        }else if(result.error() == CreateRideError.LIMIT_REACHED){
            status = HttpStatus.CONFLICT;
        }

        return ResponseEntity.status(status).body(new ApiError(status.value(), result.failureReason()));
    }

    @GetMapping
    public ResponseEntity<?> getAvailableRider(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size){
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE){ // Failure path //
            return ResponseEntity.badRequest().body(new ApiError(400, "Page must be 0 or more and size between 1 and 50"));
        }

        Page<RideView> rides = ridePort.getAvailableRides(PageRequest.of(page, size, Sort.by("departureTime")));

        return ResponseEntity.ok(new RidePageResponse(rides.getContent(), page, size, rides.getTotalElements(), rides.getTotalPages()));
    }

    @GetMapping("/mine")
    public ResponseEntity<?> getDriverRides(@AuthenticationPrincipal Jwt token, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size){
        if(page < 0 || size < 1 || size > MAX_PAGE_SIZE){ // Failure path //
            return ResponseEntity.badRequest().body(new ApiError(400, "Page must be 0 or more and size between 1 and 50"));
        }

        long driverId = Long.parseLong(token.getSubject());
        Page<RideView> rides = ridePort.getDriverRides(driverId, PageRequest.of(page, size, Sort.by("departureTime")));

        return ResponseEntity.ok(new RidePageResponse(rides.getContent(), page, size, rides.getTotalElements(), rides.getTotalPages()));
    }
}
