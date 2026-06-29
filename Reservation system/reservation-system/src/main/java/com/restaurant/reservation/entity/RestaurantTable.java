package com.restaurant.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "restaurant_tables")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "Table 1", "Window Table", "Private Room"
    @NotBlank(message = "Table name is required")
    @Column(nullable = false)
    private String name;

    // How many people the table can seat
    @Min(value = 1, message = "Capacity must be at least 1")
    @Column(nullable = false)
    private int capacity;

    // e.g. "indoor", "outdoor", "private"
    private String location;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;  // soft-disable tables under maintenance

    // A table can have many reservations over time
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reservation> reservations;
}
