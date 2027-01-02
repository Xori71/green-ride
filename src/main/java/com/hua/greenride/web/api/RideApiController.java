package com.hua.greenride.web.api;

import com.hua.greenride.core.port.RidePort;
import com.hua.greenride.core.port.model.CreateRideError;
import com.hua.greenride.core.port.model.CreateRideRequest;
import com.hua.greenride.core.port.model.CreateRideResult;
import com.hua.greenride.core.port.model.RideView;
import com.hua.greenride.web.api.model.ApiError;
import com.hua.greenride.web.api.model.RidePageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

    @Operation(summary = "Create a ride", description = "Driver only can create rides. One driver can have up to 3 active rides")
    @ApiResponse(responseCode = "201", description = "Ride successfully created", content = @Content(schema = @Schema(implementation = RideView.class)))
    @ApiResponse(responseCode = "400", description = "Invalid Input", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Invalid Token", content = @Content)
    @ApiResponse(responseCode = "403", description = "Either a passenger or the account is banned", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Driver reached active rides limit", content = @Content(schema = @Schema(implementation = ApiError.class)))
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

    @Operation(summary = "List all available rides", description = "Shows all open rides with free seats to a logged in user")
    @ApiResponse(responseCode = "200", description = "One page of rides, each page up to 50 rides", content = @Content(schema = @Schema(implementation = RidePageResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid page or size", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Invalid token", content = @Content)
    @GetMapping
    public ResponseEntity<?> getAvailableRider(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size){
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE){ // Failure path //
            return ResponseEntity.badRequest().body(new ApiError(400, "Page must be 0 or more and size between 1 and 50"));
        }

        Page<RideView> rides = ridePort.getAvailableRides(PageRequest.of(page, size, Sort.by("departureTime")));

        return ResponseEntity.ok(new RidePageResponse(rides.getContent(), page, size, rides.getTotalElements(), rides.getTotalPages()));
    }

    @Operation(summary = "List all rides of said driver", description = "Shows the rides of the logged in driver. Only drivers can access")
    @ApiResponse(responseCode = "200", description = "One page of rides", content = @Content(schema = @Schema(implementation = RidePageResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid page or size", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Invalid token", content = @Content)
    @ApiResponse(responseCode = "403", description = "A passenger tried to access", content = @Content)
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
