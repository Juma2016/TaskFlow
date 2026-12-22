package com.taskflow.service;

import com.taskflow.db.TaskRepository;
import com.taskflow.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceMutationTest {

    private final TaskRepository repository = mock(TaskRepository.class);
    private final TaskService service = new TaskService(repository);

    @Test
    void shouldReturnFilteredTasks() {
        TaskFilterCriteria criteria = new TaskFilterCriteria();
        Task task = new Task();

        when(repository.findAll(criteria)).thenReturn(List.of(task));

        assertEquals(List.of(task), service.getAllTasks(criteria));
    }

    @Test
    void shouldUpdateAllTaskFields() {
        Task task = new Task(
                "1", "Old title", "Old description",
                Priority.NIEDRIG, null,
                TaskStatus.OFFEN, LocalDateTime.now());

        when(repository.findById("1")).thenReturn(Optional.of(task));
        when(repository.update(task)).thenReturn(true);

        LocalDate dueDate = LocalDate.of(2027, 1, 15);

        Task updated = service.updateTask(
                "1", "New title", "New description",
                Priority.HOCH, dueDate,
                TaskStatus.ABGESCHLOSSEN
        ).orElseThrow();

        assertAll(
                () -> assertEquals("New title", updated.getTitle()),
                () -> assertEquals("New description", updated.getDescription()),
                () -> assertEquals(Priority.HOCH, updated.getPriority()),
                () -> assertEquals(dueDate.atStartOfDay(), updated.getDueDate()),
                () -> assertEquals(TaskStatus.ABGESCHLOSSEN, updated.getStatus())
        );
    }

    @Test
    void shouldRemoveDueDate() {
        Task task = new Task(
                "2", "Task", "Description",
                Priority.MITTEL, LocalDateTime.now(),
                TaskStatus.OFFEN, LocalDateTime.now());

        when(repository.findById("2")).thenReturn(Optional.of(task));
        when(repository.update(task)).thenReturn(true);

        Task updated = service.updateTask(
                "2", "Task", "Description",
                Priority.MITTEL, null, TaskStatus.OFFEN
        ).orElseThrow();

        assertNull(updated.getDueDate());
    }

    @Test
    void shouldReturnTrueWhenTaskIsDeleted() {
        when(repository.deleteById("1")).thenReturn(true);

        assertTrue(service.deleteTask("1"));
    }
}
