package com.wedding.venuebooking.controller;

import com.wedding.venuebooking.model.User;
import com.wedding.venuebooking.model.Venue;
import com.wedding.venuebooking.repository.VenueRepository;
import com.wedding.venuebooking.service.CustomUserDetails;
import com.wedding.venuebooking.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor")
@CrossOrigin(origins = "http://localhost:3000")
public class VendorController {

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private VenueService venueService;

    // Get venues owned by this vendor
    @GetMapping("/venues")
    public List<Venue> getMyVenues(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User owner = userDetails.getUser();
        return venueRepository.findByOwner(owner);
    }

    // Add new venue
    @PostMapping("/venues")
    public Venue addVenue(@RequestBody Venue venue,
                          Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User owner = userDetails.getUser();

        venue.setOwner(owner);
        venue.setAvailable(true); // optional
        venue.setActive(false); // owner cannot self-approve

        return venueRepository.save(venue);
    }

    // Update venue
    @PutMapping("/venues/{id}")
    public Venue updateVenue(@PathVariable Long id,
                             @RequestBody Venue updatedVenue,
                             Authentication authentication) {

        Venue venue = venueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found"));

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User owner = userDetails.getUser();

        if (!venue.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Not authorized");
        }

        venue.setName(updatedVenue.getName());
        venue.setLocation(updatedVenue.getLocation());
        venue.setPricePerDay(updatedVenue.getPricePerDay());
        venue.setCapacity(updatedVenue.getCapacity());
        venue.setDescription(updatedVenue.getDescription());
        venue.setType(updatedVenue.getType());

        // owner cannot self-approve
        // venue.setActive(updatedVenue.isActive());

        return venueService.addVenue(venue);
    }
}
