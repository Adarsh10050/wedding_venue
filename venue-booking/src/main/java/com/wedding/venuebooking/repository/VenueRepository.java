package com.wedding.venuebooking.repository;

import com.wedding.venuebooking.model.Venue;
import com.wedding.venuebooking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VenueRepository extends JpaRepository<Venue, Long> {

    // Find all active venues
    List<Venue> findByActiveTrue();

    // Find venues by owner
    List<Venue> findByOwner(User owner);
}
