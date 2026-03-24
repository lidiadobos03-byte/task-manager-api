package com.lidiadobos.taskmanager.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "logging.level.root=INFO")
@Sql(
        statements = {
                "DELETE FROM tasks",
                "INSERT INTO tasks (id, title, description, status, priority, due_date, completed_at, created_at, updated_at) VALUES " +
                        "(1, 'Write interview notes', 'Summarise project decisions.', 'TODO', 'HIGH', DATEADD('DAY', 1, CURRENT_DATE), NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), " +
                        "(2, 'Refactor auth flow', 'Remove duplicated validation.', 'IN_PROGRESS', 'MEDIUM', DATEADD('DAY', -1, CURRENT_DATE), NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP), " +
                        "(3, 'Ship onboarding email', 'Already delivered to staging.', 'DONE', 'LOW', DATEADD('DAY', -2, CURRENT_DATE), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                "ALTER TABLE tasks ALTER COLUMN id RESTART WITH 4"
        },
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
)
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getTasksReturnsSeededTasks() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].title").value("Ship onboarding email"));
    }

    @Test
    void getTasksWithFiltersReturnsMatchingTask() throws Exception {
        mockMvc.perform(get("/tasks")
                        .param("status", "IN_PROGRESS")
                        .param("overdue", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    void getSummaryReturnsCountsAndCompletionRate() throws Exception {
        mockMvc.perform(get("/tasks/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks").value(3))
                .andExpect(jsonPath("$.todoTasks").value(1))
                .andExpect(jsonPath("$.inProgressTasks").value(1))
                .andExpect(jsonPath("$.doneTasks").value(1))
                .andExpect(jsonPath("$.overdueTasks").value(1))
                .andExpect(jsonPath("$.completionRate").value(33.3));
    }

    @Test
    void createTaskReturnsCreatedTask() throws Exception {
        TaskRequest request = new TaskRequest(
                "Prepare task manager demo",
                "Walk through filtering and summary endpoints.",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(3)
        );

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/tasks/")))
                .andExpect(jsonPath("$.title").value("Prepare task manager demo"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void createTaskWithBlankTitleReturnsBadRequest() throws Exception {
        TaskRequest request = new TaskRequest(
                " ",
                "Walk through filtering and summary endpoints.",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(3)
        );

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    void updateTaskReturnsUpdatedTaskWithCompletionTimestamp() throws Exception {
        TaskRequest request = new TaskRequest(
                "Ship updated interview notes",
                "Include architecture and testing highlights.",
                TaskStatus.DONE,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(2)
        );

        mockMvc.perform(put("/tasks/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.completedAt").isNotEmpty());
    }

    @Test
    void patchStatusUpdatesTaskStatus() throws Exception {
        TaskStatusUpdateRequest request = new TaskStatusUpdateRequest(TaskStatus.IN_PROGRESS);

        mockMvc.perform(patch("/tasks/{id}/status", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.completedAt").isEmpty());
    }

    @Test
    void completeTaskReturnsConflictWhenAlreadyDone() throws Exception {
        mockMvc.perform(post("/tasks/{id}/complete", 3))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Task with id 3 is already completed."));
    }

    @Test
    void getMissingTaskReturnsNotFound() throws Exception {
        mockMvc.perform(get("/tasks/{id}", 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task with id 99 was not found."));
    }

    @Test
    void deleteTaskRemovesTask() throws Exception {
        mockMvc.perform(delete("/tasks/{id}", 1))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }
}
