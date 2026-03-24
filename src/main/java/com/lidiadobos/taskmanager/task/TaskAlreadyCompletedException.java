package com.lidiadobos.taskmanager.task;

public class TaskAlreadyCompletedException extends RuntimeException {

    public TaskAlreadyCompletedException(Long id) {
        super("Task with id " + id + " is already completed.");
    }
}

