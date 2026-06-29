package com.restaurant.reservation.dto;

import com.restaurant.reservation.entity.ReservationStatus;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

// ── Request DTOs (what the client sends) ─────────────────────────────────────

public class ReservationDTOs {

    @Data
    public static class CreateReservationRequest {
        @NotBlank(message = "Customer name is required")
        private String customerName;

        @NotBlank(message = "Phone number is required")
        private String customerPhone;

        private String customerEmail;

        @NotNull(message = "Reservation date and time is required")
        @Future(message = "Reservation must be in the future")
        private LocalDateTime reservationTime;

        private int durationMinutes = 120;

        @Min(value = 1, message = "At least 1 guest required")
        private int guestCount;

        @NotNull(message = "Table ID is required")
        private Long tableId;

        private String specialRequests;
    }

    @Data
    public static class UpdateReservationRequest {
        private String customerName;
        private String customerPhone;
        private String customerEmail;
        private LocalDateTime reservationTime;
        private int durationMinutes;
        private int guestCount;
        private String specialRequests;
        private ReservationStatus status;
    }

    // ── Response DTOs (what the API returns) ─────────────────────────────────

    @Data
    @Builder
    public static class ReservationResponse {
        private Long id;
        private String customerName;
        private String customerPhone;
        private String customerEmail;
        private LocalDateTime reservationTime;
        private LocalDateTime endTime;
        private int durationMinutes;
        private int guestCount;
        private String specialRequests;
        private ReservationStatus status;
        private TableSummary table;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    public static class TableSummary {
        private Long id;
        private String name;
        private int capacity;
        private String location;
    }
}
