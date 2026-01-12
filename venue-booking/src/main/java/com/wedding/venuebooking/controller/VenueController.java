package com.wedding.venuebooking.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.wedding.venuebooking.model.Venue;
import com.wedding.venuebooking.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venues")
public class VenueController {

    @Autowired
    private VenueService venueService;

    // 🔐 OWNER ONLY
    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER','VENDOR')")
    public Venue addVenue(@RequestBody Venue venue) {
        return venueService.addVenue(venue);
    }

    // 🌍 PUBLIC (CUSTOMER)
    @GetMapping
    public List<Venue> getAllVenues() {
        return venueService.getAllVenues();
    }

    // 🌍 PUBLIC
    @GetMapping("/{id}")
    public Venue getVenue(@PathVariable Long id) {
        return venueService.getVenueById(id);
    }
}
