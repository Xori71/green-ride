package com.hua.greenride.web.ui;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PassengerHistoryController {
    // Times are stored in UTC, but people want to read them in local time
    private static final ZoneId APP_ZONE = ZoneId.of("Europe/Athens");
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ENGLISH).withZone(APP_ZONE);
    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH).withZone(APP_ZONE);

    // What the page shows for one past trip
    public record TripCard(
        String origin,
        String destination,
        String dateText,
        String timeText,
        String priceText,
        String statusText,
        boolean cancelled
    ) {}

    @GetMapping("/passenger/history")
    public String history(final Model model) {
        /* TEMPORARY: there is no Booking yet, so these trips are made up.
           When a booking port exists, replace sampleTrips() with the passenger's
           real bookings mapped to TripCard, and remove the sampleData flag */
        model.addAttribute("trips", sampleTrips());
        model.addAttribute("sampleData", true);
        return "passenger/history";
    }

    private List<TripCard> sampleTrips() {
        return List.of(
            sampleTrip("Pagrati", "Kentro", 2, 14, 30, "4.00 \u20AC", false),
            sampleTrip("Xrysostomou Smyrnis 16", "Karaiskaki", 6, 9, 0, "7.00 \u20AC", false),
            sampleTrip("Xrysostomou Smyrnis 16", "AA", 11, 18, 15, "67.00 \u20AC", true),
            sampleTrip("Harokopeio", "Panteio", 16, 20, 0, "69.00 \u20AC", false),
            sampleTrip("Mesogeion 46", "Gentlemen's big bong group", 23, 8, 45, "Free", false)
        );
    }

    private TripCard sampleTrip(
        final String origin,
        final String destination,
        final int daysAgo,
        final int hour,
        final int minute,
        final String priceText,
        final boolean cancelled
    ) {
        final Instant when = LocalDate.now(APP_ZONE).minusDays(daysAgo)
            .atTime(hour, minute).atZone(APP_ZONE).toInstant();

        return new TripCard(
            origin,
            destination,
            DATE_FORMAT.format(when),
            TIME_FORMAT.format(when),
            priceText,
            cancelled ? "Cancelled" : "Completed",
            cancelled
        );
    }
}