package com.restaurant.reservation.service;

import com.restaurant.reservation.dto.TableDTOs.*;
import com.restaurant.reservation.entity.RestaurantTable;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.repository.TableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TableService {

    private final TableRepository tableRepository;

    public List<TableResponse> getAllTables() {
        return tableRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public TableResponse getTableById(Long id) {
        return toResponse(findTableOrThrow(id));
    }

    @Transactional
    public TableResponse createTable(CreateTableRequest request) {
        RestaurantTable table = RestaurantTable.builder()
                .name(request.getName())
                .capacity(request.getCapacity())
                .location(request.getLocation())
                .active(true)
                .build();
        return toResponse(tableRepository.save(table));
    }

    @Transactional
    public TableResponse updateTable(Long id, CreateTableRequest request) {
        RestaurantTable table = findTableOrThrow(id);
        table.setName(request.getName());
        table.setCapacity(request.getCapacity());
        table.setLocation(request.getLocation());
        return toResponse(tableRepository.save(table));
    }

    @Transactional
    public void deactivateTable(Long id) {
        RestaurantTable table = findTableOrThrow(id);
        table.setActive(false);
        tableRepository.save(table);
    }

    // Core availability check: which tables are free for the given slot?
    public List<AvailableTableResponse> getAvailableTables(
            LocalDateTime startTime, int durationMinutes, int guestCount) {
        LocalDateTime endTime = startTime.plusMinutes(durationMinutes);
        return tableRepository.findAvailableTables(startTime, endTime, guestCount)
                .stream()
                .map(t -> AvailableTableResponse.builder()
                        .id(t.getId())
                        .name(t.getName())
                        .capacity(t.getCapacity())
                        .location(t.getLocation())
                        .build())
                .toList();
    }

    public RestaurantTable findTableOrThrow(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private TableResponse toResponse(RestaurantTable t) {
        return TableResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .capacity(t.getCapacity())
                .location(t.getLocation())
                .active(t.isActive())
                .build();
    }
}
