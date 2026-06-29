package com.restaurant.reservation;

import com.restaurant.reservation.dto.ReservationDTOs.CreateReservationRequest;
import com.restaurant.reservation.entity.Reservation;
import com.restaurant.reservation.entity.ReservationStatus;
import com.restaurant.reservation.entity.RestaurantTable;
import com.restaurant.reservation.exception.TableNotAvailableException;
import com.restaurant.reservation.repository.ReservationRepository;
import com.restaurant.reservation.service.ReservationService;
import com.restaurant.reservation.service.TableService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private TableService tableService;

    @InjectMocks
    private ReservationService reservationService;

    private RestaurantTable mockTable;
    private CreateReservationRequest validRequest;

    @BeforeEach
    void setUp() {
        mockTable = RestaurantTable.builder()
                .id(1L)
                .name("Table 1")
                .capacity(4)
                .active(true)
                .build();

        validRequest = new CreateReservationRequest();
        validRequest.setCustomerName("Raj Shah");
        validRequest.setCustomerPhone("9876543210");
        validRequest.setTableId(1L);
        validRequest.setGuestCount(2);
        validRequest.setDurationMinutes(120);
        validRequest.setReservationTime(LocalDateTime.now().plusDays(1));
    }

    @Test
    void createReservation_success() {
        when(tableService.findTableOrThrow(1L)).thenReturn(mockTable);
        when(reservationRepository.existsConflict(any(), any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any())).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        var response = reservationService.createReservation(validRequest);

        assertNotNull(response);
        assertEquals("Raj Shah", response.getCustomerName());
        assertEquals(ReservationStatus.CONFIRMED, response.getStatus());
    }

    @Test
    void createReservation_doubleBooking_throwsException() {
        when(tableService.findTableOrThrow(1L)).thenReturn(mockTable);
        // Simulate existing booking at same time
        when(reservationRepository.existsConflict(any(), any(), any(), any())).thenReturn(true);

        assertThrows(TableNotAvailableException.class,
                () -> reservationService.createReservation(validRequest));
    }

    @Test
    void createReservation_tableCapacityExceeded_throwsException() {
        validRequest.setGuestCount(10); // table only holds 4
        when(tableService.findTableOrThrow(1L)).thenReturn(mockTable);

        assertThrows(TableNotAvailableException.class,
                () -> reservationService.createReservation(validRequest));
    }
}
