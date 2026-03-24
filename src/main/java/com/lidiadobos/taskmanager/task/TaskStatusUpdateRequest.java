package com.lidiadobos.taskmanager.task;

import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(
        @NotNull(message = "must not be null")
        TaskStatus status
) {
}

