package com.hua.greenride.web.ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hua.greenride.core.port.RidePort;
import com.hua.greenride.core.port.model.RideView;

@Controller
public class PassengerRideController {
    private static final int PAGE_SIZE = 5;

    // Times are stored in UTC, but people want to read them in local time
    private static final ZoneId APP_ZONE = ZoneId.of("Europe/Athens");
    private static final DateTimeFormatter DEPARTURE_FORMAT =
        DateTimeFormatter.ofPattern("EEE d MMM yyyy, HH:mm", Locale.ENGLISH).withZone(APP_ZONE);

    // The controller talks to the port (interface), not to RideService directly
    private final RidePort ridePort;

    public PassengerRideController(final RidePort ridePort) {
        if (ridePort == null) throw new NullPointerException();
        this.ridePort = ridePort;
    }

    /* What the page shows for one ride. It is built here so the HTML has no
       formatting logic, and the core RideView does not depend on the web layer */
    public record RideCard(
        Long id,
        String departure,
        String destination,
        String departureText,
        String driverName,
        String priceText,
        int availableSeats,
        int totalSeats
    ) {}

    @GetMapping("/passenger/rides")
    public String availableRides(@RequestParam(defaultValue = "0") final int page, final Model model) {
        // Soonest departures first, and a negative page number is treated as the first page
        final Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("departureTime").ascending());

        final Page<RideCard> rides = ridePort.getAvailableRides(pageable).map(this::toCard);
        model.addAttribute("rides", rides);
        return "passenger/rides";
    }

    private RideCard toCard(final RideView ride) {
        return new RideCard(
            ride.id(),
            ride.departure(),
            ride.destination(),
            DEPARTURE_FORMAT.format(ride.departureTime()),
            ride.driverName() != null ? ride.driverName() : "Unknown driver",
            formatPrice(ride.price()),
            ride.availableSeats(),
            ride.totalSeats()
        );
    }

    private static String formatPrice(final BigDecimal price) {
        if (price.signum() == 0) return "Free";
        // \u20AC is the euro sign, written as an escape so the file encoding in Eclipse cannot break it
        return price.setScale(2, RoundingMode.HALF_UP).toPlainString() + " \u20AC";
    }
}