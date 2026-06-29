package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.ReservationDTOs.*;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.RestaurantTable;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.TableNotAvailableException;
import com.restaurant.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableService tableService;

    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        RestaurantTable table = tableService.findTableOrThrow(request.getTableId());

        // Validate table has enough seats
        if (table.getCapacity() < request.getGuestCount()) {
            throw new TableNotAvailableException(
                String.format("Table '%s' holds %d guests but you need %d seats.",
                    table.getName(), table.getCapacity(), request.getGuestCount()));
        }

        // Check for double-booking (the most critical reliability check)
        LocalDateTime endTime = request.getReservationTime()
                .plusMinutes(request.getDurationMinutes());
        boolean hasConflict = reservationRepository.existsConflict(
                request.getTableId(),
                request.getReservationTime(),
                endTime,
                -1L // -1 means no reservation to exclude (new booking)
        );
        if (hasConflict) {
            throw new TableNotAvailableException(
                String.format("Table '%s' is already booked between %s and %s.",
                    table.getName(), request.getReservationTime(), endTime));
        }

        Reservation reservation = Reservation.builder()
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .customerEmail(request.getCustomerEmail())
                .reservationTime(request.getReservationTime())
                .durationMinutes(request.getDurationMinutes())
                .guestCount(request.getGuestCount())
                .specialRequests(request.getSpecialRequests())
                .status(ReservationStatus.CONFIRMED)
                .table(table)
                .build();

        return toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse getReservation(Long id) {
        return toResponse(findOrThrow(id));
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ReservationResponse> getReservationsByDate(LocalDateTime date) {
        return reservationRepository.findByDate(date).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, UpdateReservationRequest request) {
        Reservation existing = findOrThrow(id);

        // If changing time/table, re-check for conflicts
        if (request.getReservationTime() != null) {
            int duration = request.getDurationMinutes() > 0
                    ? request.getDurationMinutes()
                    : existing.getDurationMinutes();
            LocalDateTime newEnd = request.getReservationTime().plusMinutes(duration);

            boolean conflict = reservationRepository.existsConflict(
                    existing.getTable().getId(),
                    request.getReservationTime(),
                    newEnd,
                    id // exclude current reservation from conflict check
            );
            if (conflict) {
                throw new TableNotAvailableException(
                    "Table is already booked for the new requested time slot.");
            }
            existing.setReservationTime(request.getReservationTime());
        }

        if (request.getCustomerName() != null) existing.setCustomerName(request.getCustomerName());
        if (request.getCustomerPhone() != null) existing.setCustomerPhone(request.getCustomerPhone());
        if (request.getCustomerEmail() != null) existing.setCustomerEmail(request.getCustomerEmail());
        if (request.getDurationMinutes() > 0) existing.setDurationMinutes(request.getDurationMinutes());
        if (request.getGuestCount() > 0) existing.setGuestCount(request.getGuestCount());
        if (request.getSpecialRequests() != null) existing.setSpecialRequests(request.getSpecialRequests());
        if (request.getStatus() != null) existing.setStatus(request.getStatus());

        return toResponse(reservationRepository.save(existing));
    }

    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = findOrThrow(id);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    private Reservation findOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id));
    }

    private ReservationResponse toResponse(Reservation r) {
        return ReservationResponse.builder()
                .id(r.getId())
                .customerName(r.getCustomerName())
                .customerPhone(r.getCustomerPhone())
                .customerEmail(r.getCustomerEmail())
                .reservationTime(r.getReservationTime())
                .endTime(r.getEndTime())
                .durationMinutes(r.getDurationMinutes())
                .guestCount(r.getGuestCount())
                .specialRequests(r.getSpecialRequests())
                .status(r.getStatus())
                .table(TableSummary.builder()
                        .id(r.getTable().getId())
                        .name(r.getTable().getName())
                        .capacity(r.getTable().getCapacity())
                        .location(r.getTable().getLocation())
                        .build())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
