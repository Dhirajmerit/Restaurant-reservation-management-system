package com.restaurant.reservation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

public class TableDTOs {

    @Data
    public static class CreateTableRequest {
        @NotBlank(message = "Table name is required")
        private String name;

        @Min(value = 1, message = "Capacity must be at least 1")
        private int capacity;

        private String location;
    }

    @Data
    @Builder
    public static class TableResponse {
        private Long id;
        private String name;
        private int capacity;
        private String location;
        private boolean active;
    }

    @Data
    @Builder
    public static class AvailableTableResponse {
        private Long id;
        private String name;
        private int capacity;
        private String location;
    }
}
