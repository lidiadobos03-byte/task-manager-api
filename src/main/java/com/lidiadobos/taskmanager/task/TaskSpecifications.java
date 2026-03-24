package com.lidiadobos.taskmanager.task;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Locale;

public final class TaskSpecifications {

    private TaskSpecifications() {
    }

    public static Specification<TaskEntity> hasStatus(TaskStatus status) {
        return (root, query, criteriaBuilder) ->
                status == null ? null : criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<TaskEntity> hasPriority(TaskPriority priority) {
        return (root, query, criteriaBuilder) ->
                priority == null ? null : criteriaBuilder.equal(root.get("priority"), priority);
    }

    public static Specification<TaskEntity> hasOverdueFlag(Boolean overdue, LocalDate today) {
        if (overdue == null) {
            return null;
        }

        return (root, query, criteriaBuilder) -> overdue
                ? criteriaBuilder.and(
                        criteriaBuilder.lessThan(root.<LocalDate>get("dueDate"), today),
                        criteriaBuilder.notEqual(root.get("status"), TaskStatus.DONE)
                )
                : criteriaBuilder.or(
                        criteriaBuilder.greaterThanOrEqualTo(root.<LocalDate>get("dueDate"), today),
                        criteriaBuilder.equal(root.get("status"), TaskStatus.DONE)
                );
    }

    public static Specification<TaskEntity> matchesSearch(String search) {
        if (!StringUtils.hasText(search)) {
            return null;
        }

        String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.<String>get("title")), pattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.<String>get("description")), pattern)
        );
    }
}
