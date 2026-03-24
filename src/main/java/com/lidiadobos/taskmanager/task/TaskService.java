package com.lidiadobos.taskmanager.task;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, Clock clock) {
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks(TaskStatus status, TaskPriority priority, Boolean overdue, String search) {
        Specification<TaskEntity> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        specification = specification.and(TaskSpecifications.hasStatus(status));
        specification = specification.and(TaskSpecifications.hasPriority(priority));
        specification = specification.and(TaskSpecifications.hasOverdueFlag(overdue, LocalDate.now(clock)));
        specification = specification.and(TaskSpecifications.matchesSearch(search));

        return taskRepository.findAll(
                        specification,
                        Sort.by(Sort.Order.asc("dueDate"), Sort.Order.asc("id"))
                )
                .stream()
                .map(TaskResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long id) {
        return TaskResponse.fromEntity(findTaskById(id));
    }

    @Transactional(readOnly = true)
    public TaskSummaryResponse getSummary() {
        long totalTasks = taskRepository.count();
        long todoTasks = taskRepository.count(TaskSpecifications.hasStatus(TaskStatus.TODO));
        long inProgressTasks = taskRepository.count(TaskSpecifications.hasStatus(TaskStatus.IN_PROGRESS));
        long doneTasks = taskRepository.count(TaskSpecifications.hasStatus(TaskStatus.DONE));
        long overdueTasks = taskRepository.count(TaskSpecifications.hasOverdueFlag(true, LocalDate.now(clock)));

        double completionRate = totalTasks == 0
                ? 0.0
                : BigDecimal.valueOf(doneTasks * 100.0 / totalTasks)
                .setScale(1, RoundingMode.HALF_UP)
                .doubleValue();

        return new TaskSummaryResponse(
                totalTasks,
                todoTasks,
                inProgressTasks,
                doneTasks,
                overdueTasks,
                completionRate
        );
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        TaskEntity task = new TaskEntity();
        applyTaskRequest(task, request);
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        TaskEntity task = findTaskById(id);
        applyTaskRequest(task, request);
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatusUpdateRequest request) {
        TaskEntity task = findTaskById(id);
        applyStatus(task, request.status());
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse completeTask(Long id) {
        TaskEntity task = findTaskById(id);
        if (task.getStatus() == TaskStatus.DONE) {
            throw new TaskAlreadyCompletedException(id);
        }

        applyStatus(task, TaskStatus.DONE);
        return TaskResponse.fromEntity(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }

        taskRepository.deleteById(id);
    }

    private TaskEntity findTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    private void applyTaskRequest(TaskEntity task, TaskRequest request) {
        task.setTitle(normalizeTitle(request.title()));
        task.setDescription(normalizeDescription(request.description()));
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        applyStatus(task, request.status());
    }

    private void applyStatus(TaskEntity task, TaskStatus status) {
        task.setStatus(status);
        if (status == TaskStatus.DONE) {
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(Instant.now(clock));
            }
            return;
        }

        task.setCompletedAt(null);
    }

    private String normalizeTitle(String title) {
        return title.trim().replaceAll("\\s+", " ");
    }

    private String normalizeDescription(String description) {
        if (description == null) {
            return null;
        }

        String trimmedDescription = description.trim();
        return trimmedDescription.isBlank() ? null : trimmedDescription;
    }
}
