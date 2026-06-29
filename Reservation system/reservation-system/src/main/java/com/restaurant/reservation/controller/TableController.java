package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.TableDTOs.*;
import com.restaurant.reservation.service.TableService;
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
@RequestMapping("/api/tables")
@RequiredArgsConstructor
@Tag(name = "Tables", description = "Manage restaurant tables and check availability")
@CrossOrigin(origins = "*") // Allow any frontend to call this API (restrict in production)
public class TableController {

    private final TableService tableService;

    @GetMapping
    @Operation(summary = "Get all tables")
    public ResponseEntity<List<TableResponse>> getAllTables() {
        return ResponseEntity.ok(tableService.getAllTables());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single table by ID")
    public ResponseEntity<TableResponse> getTable(@PathVariable Long id) {
        return ResponseEntity.ok(tableService.getTableById(id));
    }

    @PostMapping
    @Operation(summary = "Add a new table")
    public ResponseEntity<TableResponse> createTable(
            @Valid @RequestBody CreateTableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tableService.createTable(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a table")
    public ResponseEntity<TableResponse> updateTable(
            @PathVariable Long id,
            @Valid @RequestBody CreateTableRequest request) {
        return ResponseEntity.ok(tableService.updateTable(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deactivate a table (soft delete)")
    public ResponseEntity<Void> deactivateTable(@PathVariable Long id) {
        tableService.deactivateTable(id);
        return ResponseEntity.noContent().build();
    }

    // This is what your booking form calls: GET /api/tables/available?dateTime=...&guests=4&duration=120
    @GetMapping("/available")
    @Operation(summary = "Find available tables for a given date, time and party size")
    public ResponseEntity<List<AvailableTableResponse>> getAvailableTables(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime,
            @RequestParam int guests,
            @RequestParam(defaultValue = "120") int duration) {
        return ResponseEntity.ok(tableService.getAvailableTables(dateTime, duration, guests));
    }
}
