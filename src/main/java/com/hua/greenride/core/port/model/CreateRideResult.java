package com.hua.greenride.core.port.model;

public record CreateRideResult(boolean created, CreateRideError error,String failureReason, RideView rideView ) {
    public static CreateRideResult success(final RideView rideView) {
        if (rideView == null)
            throw new NullPointerException();
        return new CreateRideResult(true, null, null, rideView);
    }
    public static CreateRideResult fail(final CreateRideError error, String failureReason) {
        if (failureReason == null)
            throw new NullPointerException();
        if (failureReason.isBlank())
            throw new IllegalArgumentException();
        return new CreateRideResult(false, error, failureReason, null);
    }

}
