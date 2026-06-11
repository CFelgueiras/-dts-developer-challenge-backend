package uk.gov.hmcts.reform.dev;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.hmcts.reform.dev.exceptions.TaskNotFoundException;
import uk.gov.hmcts.reform.dev.models.Task;
import uk.gov.hmcts.reform.dev.models.TaskStatus;
import uk.gov.hmcts.reform.dev.repositories.TaskRepository;
import uk.gov.hmcts.reform.dev.services.TaskService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task();
        task.setId("task-1");
        task.setTitle("Prepare hearing notes");
        task.setDescription("Review the case bundle");
        task.setStatus(TaskStatus.TODO);
        task.setDueDateTime(LocalDateTime.now().plusDays(2));
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void shouldReturnAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("task-1");
        assertThat(result.get(0).getTitle()).isEqualTo("Prepare hearing notes");

        verify(taskRepository).findAll();
    }

    @Test
    void shouldReturnTasksByStatus() {
        when(taskRepository.findByStatus(TaskStatus.TODO)).thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByStatus(TaskStatus.TODO);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(TaskStatus.TODO);

        verify(taskRepository).findByStatus(TaskStatus.TODO);
    }

    @Test
    void shouldReturnTaskById() {
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));

        Task result = taskService.getTaskById("task-1");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("task-1");

        verify(taskRepository).findById("task-1");
    }

    @Test
    void shouldThrowWhenTaskNotFoundById() {
        when(taskRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById("missing-id"))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessage("Task not found with id: missing-id");

        verify(taskRepository).findById("missing-id");
    }

    @Test
    void shouldCreateTask() {
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Prepare hearing notes");

        verify(taskRepository).save(task);
    }

    @Test
    void shouldUpdateTaskStatus() {
        when(taskRepository.findById("task-1")).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.updateTaskStatus("task-1", TaskStatus.DONE);

        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);

        verify(taskRepository).findById("task-1");
        verify(taskRepository).save(task);
    }

    @Test
    void shouldThrowWhenUpdatingMissingTaskStatus() {
        when(taskRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTaskStatus("missing-id", TaskStatus.DONE))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessage("Task not found with id: missing-id");

        verify(taskRepository).findById("missing-id");
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldDeleteTask() {
        when(taskRepository.existsById("task-1")).thenReturn(true);

        taskService.deleteTask("task-1");

        verify(taskRepository).existsById("task-1");
        verify(taskRepository).deleteById("task-1");
    }

    @Test
    void shouldThrowWhenDeletingMissingTask() {
        when(taskRepository.existsById("missing-id")).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask("missing-id"))
            .isInstanceOf(TaskNotFoundException.class)
            .hasMessage("Task not found with id: missing-id");

        verify(taskRepository).existsById("missing-id");
        verify(taskRepository, never()).deleteById(anyString());
    }
}
