package com.restaurant.reservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Customer name is required")
    @Column(nullable = false)
    private String customerName;

    @NotBlank(message = "Customer phone is required")
    @Column(nullable = false)
    private String customerPhone;

    private String customerEmail;

    // When the reservation starts
    @NotNull(message = "Reservation date/time is required")
    @Future(message = "Reservation must be in the future")
    @Column(nullable = false)
    private LocalDateTime reservationTime;

    // How long the table is held (default 2 hours)
    @Builder.Default
    private int durationMinutes = 120;

    @Min(value = 1, message = "Guest count must be at least 1")
    @Column(nullable = false)
    private int guestCount;

    private String specialRequests;

    // PENDING → CONFIRMED → CANCELLED / COMPLETED
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.PENDING;

    // Which table is booked
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private RestaurantTable table;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Computed: when the reservation ends (for overlap detection)
    public LocalDateTime getEndTime() {
        return reservationTime.plusMinutes(durationMinutes);
    }
}
