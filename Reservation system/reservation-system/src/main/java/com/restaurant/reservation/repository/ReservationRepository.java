package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // All reservations for a specific table (for admin view)
    List<Reservation> findByTableIdOrderByReservationTimeAsc(Long tableId);

    // All reservations on a given date
    @Query("""
        SELECT r FROM Reservation r
        WHERE DATE(r.reservationTime) = DATE(:date)
        AND r.status != 'CANCELLED'
        ORDER BY r.reservationTime ASC
    """)
    List<Reservation> findByDate(@Param("date") LocalDateTime date);

    // Conflict check: does this specific table already have a booking
    // that overlaps with the requested slot? Used before confirming a booking.
    @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.table.id = :tableId
        AND r.status NOT IN ('CANCELLED')
        AND r.id != :excludeId
        AND r.reservationTime < :endTime
        AND (FUNCTION('TIMESTAMPADD', MINUTE, r.durationMinutes, r.reservationTime)) > :startTime
    """)
    boolean existsConflict(
        @Param("tableId") Long tableId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("excludeId") Long excludeId
    );

    List<Reservation> findByStatus(ReservationStatus status);
}
