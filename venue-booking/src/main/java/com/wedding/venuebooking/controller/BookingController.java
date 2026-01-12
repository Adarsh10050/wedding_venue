package com.wedding.venuebooking.controller;

import com.wedding.venuebooking.model.Booking;
import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // Create a new booking
    @PostMapping("/{venueId}")
    public Booking createBooking(@PathVariable Long venueId,
                                 @RequestParam String date,
                                 Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        LocalDate bookingDate = LocalDate.parse(date);
        return bookingService.bookVenue(user, venueId, bookingDate);
    }

    // Confirm booking (simulate success)
    @PostMapping("/confirm/{bookingId}")
    public Booking confirmBooking(@PathVariable Long bookingId) {
        return bookingService.updateBookingStatus(bookingId, "CONFIRMED");
    }

    // Cancel booking
    @PostMapping("/cancel/{bookingId}")
    public Booking cancelBooking(@PathVariable Long bookingId) {
        return bookingService.updateBookingStatus(bookingId, "CANCELLED");
    }

    // Refund booking
    @PostMapping("/refund/{bookingId}")
    public Booking refundBooking(@PathVariable Long bookingId) {
        return bookingService.updateBookingStatus(bookingId, "REFUNDED");
    }

    // Get bookings for the logged-in user
    @GetMapping("/user")
    public List<Booking> getUserBookings(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return bookingService.getBookingsByUser(user);
    }
}
