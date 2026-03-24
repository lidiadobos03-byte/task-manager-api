package com.lidiadobos.taskmanager.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "must not be blank")
        @Size(min = 3, max = 100, message = "must be between 3 and 100 characters")
        String title,

        @Size(max = 500, message = "must be at most 500 characters")
        String description,

        @NotNull(message = "must not be null")
        TaskStatus status,

        @NotNull(message = "must not be null")
        TaskPriority priority,

        @NotNull(message = "must not be null")
        LocalDate dueDate
) {
}

