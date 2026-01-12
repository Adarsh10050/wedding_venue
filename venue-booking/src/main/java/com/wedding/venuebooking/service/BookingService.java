package com.wedding.venuebooking.service;

import com.wedding.venuebooking.model.Booking;
import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.model.Venue;
import com.wedding.venuebooking.repository.BookingRepository;
import com.wedding.venuebooking.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private VenueRepository venueRepository;

    // Create a new booking
    public Booking bookVenue(User user, Long venueId, LocalDate date) {
        if (bookingRepository.existsByVenueIdAndBookingDate(venueId, date)) {
            throw new RuntimeException("Venue already booked for this date");
        }

        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new RuntimeException("Venue not found"));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVenue(venue);
        booking.setBookingDate(date);
        booking.setStatus("PENDING"); // Default status

        return bookingRepository.save(booking);
    }

    // Update booking status (CONFIRMED, CANCELLED, REFUNDED)
    public Booking updateBookingStatus(Long bookingId, String status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    // Get all bookings of a user
    public List<Booking> getBookingsByUser(User user) {
        return bookingRepository.findAll().stream()
                .filter(b -> b.getUser().getId().equals(user.getId()))
                .collect(Collectors.toList());
    }

    // Get booking by ID
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }
}
