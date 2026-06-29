package com.restaurant.reservation.repository;

import com.restaurant.reservation.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<RestaurantTable, Long> {

    // Find all active tables with enough capacity
    List<RestaurantTable> findByActiveAndCapacityGreaterThanEqual(boolean active, int capacity);

    // The key reliability query: find tables that are NOT already booked
    // during the requested time window (overlap detection).
    // A booking overlaps if: existingStart < requestedEnd AND existingEnd > requestedStart
    @Query("""
        SELECT t FROM RestaurantTable t
        WHERE t.active = true
        AND t.capacity >= :guestCount
        AND t.id NOT IN (
            SELECT r.table.id FROM Reservation r
            WHERE r.status NOT IN ('CANCELLED')
            AND r.reservationTime < :endTime
            AND (FUNCTION('TIMESTAMPADD', MINUTE, r.durationMinutes, r.reservationTime)) > :startTime
        )
        ORDER BY t.capacity ASC
    """)
    List<RestaurantTable> findAvailableTables(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime,
        @Param("guestCount") int guestCount
    );
}
