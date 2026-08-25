package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.ReservationDTOs.*;
import com.restaurant.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Create, view, update and cancel reservations")
@CrossOrigin(origins = "*") // Allow any frontend to call this API (restrict in production)

public class ReservationController {

    private final ReservationService reservationService;

    // POST /api/reservations — make a new booking
    @PostMapping
    @Operation(summary = "Create a new reservation")
    public ResponseEntity<ReservationResponse> create(
            @Valid @RequestBody CreateReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(request));
    }

    // GET /api/reservations — list all reservations (admin)
    @GetMapping
    @Operation(summary = "Get all reservations")
    public ResponseEntity<List<ReservationResponse>> getAll() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    // GET /api/reservations/{id} — view a single reservation
    @GetMapping("/{id}")
    @Operation(summary = "Get a reservation by ID")
    public ResponseEntity<ReservationResponse> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservation(id));
    }

    // GET /api/reservations/by-date?date=2025-12-25T00:00:00
    @GetMapping("/by-date")
    @Operation(summary = "Get all reservations for a specific date")
    public ResponseEntity<List<ReservationResponse>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        return ResponseEntity.ok(reservationService.getReservationsByDate(date));
    }

    // PUT /api/reservations/{id} — modify a booking
    @PutMapping("/{id}")
    @Operation(summary = "Update an existing reservation")
    public ResponseEntity<ReservationResponse> update(
            @PathVariable Long id,
            @RequestBody UpdateReservationRequest request) {
        return ResponseEntity.ok(reservationService.updateReservation(id, request));
    }

    // DELETE /api/reservations/{id} — cancel (not hard delete)
    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel a reservation")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }
}
