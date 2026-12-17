package com.restaurant.reservation.config;

import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.RestaurantTable;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Seeds sample restaurant tables and upcoming reservations on startup when the
 * database is empty, so local runs and demos have ready-to-use availability data.
 * Disable by setting {@code app.demo.seed=false} in application.yml.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo.seed", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private final TableRepository tableRepository;
    private final ReservationRepository reservationRepository;

    @Override
    @Transactional
    public void run(String... args) {
        List<RestaurantTable> tables = seedTablesIfEmpty();
        seedReservationsIfEmpty(tables);
    }

    private List<RestaurantTable> seedTablesIfEmpty() {
        if (tableRepository.count() > 0) {
            log.info("Demo table seed skipped: tables already exist ({}).", tableRepository.count());
            return tableRepository.findAll();
        }

        List<RestaurantTable> demoTables = List.of(
                RestaurantTable.builder().name("Table 1").capacity(2).location("indoor").active(true).build(),
                RestaurantTable.builder().name("Table 2").capacity(2).location("terrace").active(true).build(),
                RestaurantTable.builder().name("Table 3").capacity(4).location("indoor").active(true).build(),
                RestaurantTable.builder().name("Table 4").capacity(4).location("terrace").active(true).build(),
                RestaurantTable.builder().name("Table 5").capacity(6).location("indoor").active(true).build(),
                RestaurantTable.builder().name("Table 6").capacity(8).location("private").active(true).build(),
                RestaurantTable.builder().name("Table 7").capacity(4).location("terrace").active(false).build()
        );

        List<RestaurantTable> saved = tableRepository.saveAllAndFlush(demoTables);
        log.info("Seeded {} demo restaurant tables.", saved.size());
        return saved;
    }

    private void seedReservationsIfEmpty(List<RestaurantTable> allTables) {
        if (reservationRepository.count() > 0) {
            log.info("Demo reservation seed skipped: reservations already exist ({}).", reservationRepository.count());
            return;
        }

        List<RestaurantTable> activeTables = allTables.stream()
                .filter(RestaurantTable::isActive)
                .sorted(Comparator.comparingInt(RestaurantTable::getCapacity)
                        .thenComparing(RestaurantTable::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        if (activeTables.isEmpty()) {
            log.warn("Demo reservation seed skipped: no active tables found.");
            return;
        }

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate twoDaysOut = LocalDate.now().plusDays(2);
        LocalDate threeDaysOut = LocalDate.now().plusDays(3);

        List<Reservation> demoReservations = new ArrayList<>();

        RestaurantTable twoTopIndoor = findTableForGuests(activeTables, 2, 0);
        RestaurantTable twoTopTerrace = findTableForGuests(activeTables, 2, 1);
        RestaurantTable fourTopIndoor = findTableForGuests(activeTables, 4, 0);
        RestaurantTable fourTopTerrace = findTableForGuests(activeTables, 4, 1);
        RestaurantTable sixTop = findTableForGuests(activeTables, 6, 0);
        RestaurantTable largeRoom = findTableForGuests(activeTables, 7, 0);

        demoReservations.add(Reservation.builder()
                .customerName("Lukas Weber")
                .customerPhone("+49 89 41209811")
                .customerEmail("lukas.weber@example.de")
                .reservationTime(tomorrow.atTime(19, 0))
                .durationMinutes(120)
                .guestCount(2)
                .specialRequests("Anniversary dinner, quiet corner if possible")
                .status(ReservationStatus.CONFIRMED)
                .table(twoTopIndoor)
                .build());

        demoReservations.add(Reservation.builder()
                .customerName("Sofia Rossi")
                .customerPhone("+49 171 8432109")
                .customerEmail("sofia.rossi@example.com")
                .reservationTime(tomorrow.atTime(19, 30))
                .durationMinutes(120)
                .guestCount(Math.min(4, fourTopIndoor.getCapacity()))
                .specialRequests("One vegetarian guest")
                .status(ReservationStatus.CONFIRMED)
                .table(fourTopIndoor)
                .build());

        demoReservations.add(Reservation.builder()
                .customerName("Max Mustermann")
                .customerPhone("+49 89 99887766")
                .customerEmail("max.m@example.de")
                .reservationTime(tomorrow.atTime(19, 0))
                .durationMinutes(120)
                .guestCount(Math.min(3, fourTopTerrace.getCapacity()))
                .specialRequests("Plans changed")
                .status(ReservationStatus.CANCELLED)
                .table(fourTopTerrace)
                .build());

        demoReservations.add(Reservation.builder()
                .customerName("Elena Becker")
                .customerPhone("+49 176 55443322")
                .customerEmail("elena.becker@example.de")
                .reservationTime(tomorrow.atTime(20, 0))
                .durationMinutes(150)
                .guestCount(Math.min(7, largeRoom.getCapacity()))
                .specialRequests("Family birthday celebration")
                .status(ReservationStatus.PENDING)
                .table(largeRoom)
                .build());

        demoReservations.add(Reservation.builder()
                .customerName("Jonas Meyer")
                .customerPhone("+49 89 33221100")
                .customerEmail("jonas.meyer@example.de")
                .reservationTime(twoDaysOut.atTime(18, 30))
                .durationMinutes(120)
                .guestCount(2)
                .specialRequests("Gluten-free pasta option requested")
                .status(ReservationStatus.CONFIRMED)
                .table(twoTopTerrace)
                .build());

        demoReservations.add(Reservation.builder()
                .customerName("Hannah Klein")
                .customerPhone("+49 151 77665544")
                .customerEmail("hannah.klein@example.com")
                .reservationTime(threeDaysOut.atTime(20, 0))
                .durationMinutes(120)
                .guestCount(Math.min(5, sixTop.getCapacity()))
                .specialRequests("Business dinner")
                .status(ReservationStatus.CONFIRMED)
                .table(sixTop)
                .build());

        reservationRepository.saveAll(demoReservations);
        log.info("Seeded {} demo reservations.", demoReservations.size());
    }

    private RestaurantTable findTableForGuests(List<RestaurantTable> activeTables, int minGuests, int preferredOffset) {
        List<RestaurantTable> matching = activeTables.stream()
                .filter(t -> t.getCapacity() >= minGuests)
                .toList();
        if (!matching.isEmpty()) {
            return matching.get(Math.min(preferredOffset, matching.size() - 1));
        }
        return activeTables.get(activeTables.size() - 1);
    }
}
