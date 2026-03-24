package com.lidiadobos.taskmanager.task;

public record TaskSummaryResponse(
        long totalTasks,
        long todoTasks,
        long inProgressTasks,
        long doneTasks,
        long overdueTasks,
        double completionRate
) {
}

