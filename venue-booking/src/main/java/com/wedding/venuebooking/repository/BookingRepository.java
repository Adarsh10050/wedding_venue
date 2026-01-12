package com.wedding.venuebooking.repository;

import com.wedding.venuebooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByVenueIdAndBookingDate(Long venueId, LocalDate bookingDate);
}
