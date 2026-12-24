package com.hua.greenride.core.port.model;

public record CreateRideResult(boolean created, String failureReason, RideView rideView ) {
    public static CreateRideResult success(final RideView rideView) {
        if (rideView == null)
            throw new NullPointerException();
        return new CreateRideResult(true, null, rideView);
    }
    public static CreateRideResult fail(final String failureReason) {
        if (failureReason == null)
            throw new NullPointerException();
        if (failureReason.isBlank())
            throw new IllegalArgumentException();
        return new CreateRideResult(false, failureReason, null);
    }

}
