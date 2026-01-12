package com.wedding.venuebooking.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "venues")
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String location;

    @Column(name = "price_per_day")
    private double pricePerDay;

    private int capacity;

    private String description;

    private boolean available;

    private String type;

    // ✅ Add active field
    private boolean active = true; // default true

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;
}
