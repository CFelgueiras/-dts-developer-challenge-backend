package uk.gov.hmcts.reform.dev.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import uk.gov.hmcts.reform.dev.models.Task;
import uk.gov.hmcts.reform.dev.models.TaskStatus;
import uk.gov.hmcts.reform.dev.repositories.TaskRepository;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class TaskIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("taskdb")
        .withUsername("postgres")
        .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void shouldCreateAndRetrieveTask() throws Exception {
        String requestBody = """
            {
              "title": "Prepare hearing notes",
              "description": "Review the case bundle",
              "dueDateTime": "2026-06-20T10:00:00"
            }
            """;

        mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.title").value("Prepare hearing notes"))
            .andExpect(jsonPath("$.description").value("Review the case bundle"))
            .andExpect(jsonPath("$.status").value("TODO"));

        mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].title").value("Prepare hearing notes"));
    }

    @Test
    void shouldFilterTasksByStatus() throws Exception {
        Task todoTask = new Task();
        todoTask.setTitle("TODO task");
        todoTask.setStatus(TaskStatus.TODO);
        todoTask.setDueDateTime(LocalDateTime.now().plusDays(2));

        Task doneTask = new Task();
        doneTask.setTitle("DONE task");
        doneTask.setStatus(TaskStatus.DONE);
        doneTask.setDueDateTime(LocalDateTime.now().plusDays(3));

        taskRepository.save(todoTask);
        taskRepository.save(doneTask);

        mockMvc.perform(get("/tasks").param("status", "TODO"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].title").value("TODO task"))
            .andExpect(jsonPath("$[0].status").value("TODO"));
    }

    @Test
    void shouldUpdateTaskStatus() throws Exception {
        Task task = new Task();
        task.setTitle("Prepare hearing notes");
        task.setStatus(TaskStatus.TODO);
        task.setDueDateTime(LocalDateTime.now().plusDays(2));

        Task savedTask = taskRepository.save(task);

        String updateBody = """
            {
              "status": "DONE"
            }
            """;

        mockMvc.perform(patch("/tasks/" + savedTask.getId() + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(updateBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(savedTask.getId()))
            .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        Task task = new Task();
        task.setTitle("Task to delete");
        task.setStatus(TaskStatus.TODO);
        task.setDueDateTime(LocalDateTime.now().plusDays(2));

        Task savedTask = taskRepository.save(task);

        mockMvc.perform(delete("/tasks/" + savedTask.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/tasks/" + savedTask.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenCreatingTaskWithBlankTitle() throws Exception {
        String invalidRequest = """
            {
              "title": "",
              "description": "Invalid task",
              "dueDateTime": "2026-06-20T10:00:00"
            }
            """;

        mockMvc.perform(post("/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.messages.title").value("Title must not be blank"));
    }
}
