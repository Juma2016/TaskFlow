package com.taskflow.service;

import com.taskflow.db.TaskRepository;
import com.taskflow.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceMockitoTest {

    private TaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        repository = mock(TaskRepository.class);
        service = new TaskService(repository);
    }

    // Akzeptanzkriterium: Neue Aufgaben haben den Status OFFEN.
    @Test
    void shouldCreateTaskWithOpenStatus() {
        when(repository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        Task task = service.createTask(
                "Test", "Description", Priority.HOCH, null);

        assertEquals(TaskStatus.OFFEN, task.getStatus());
        assertNotNull(task.getId());
        verify(repository).save(task);
    }

    // Akzeptanzkriterium: Aufgaben können eine Priorität haben.
    @ParameterizedTest
    @EnumSource(Priority.class)
    void shouldCreateTaskWithPriority(Priority priority) {
        when(repository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        Task task = service.createTask(
                "Test", "Description", priority, null);

        assertEquals(priority, task.getPriority());
    }

    // Akzeptanzkriterium: Ein Fälligkeitsdatum kann gesetzt werden.
    @Test
    void shouldSetDueDate() {
        when(repository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        LocalDate date = LocalDate.now().plusDays(5);

        Task task = service.createTask(
                "Test", "Description", Priority.MITTEL, date);

        assertEquals(date.atStartOfDay(), task.getDueDate());
    }

    // Akzeptanzkriterium: Aufgaben können ohne Fälligkeitsdatum erstellt werden.
    @Test
    void shouldAllowMissingDueDate() {
        when(repository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        Task task = service.createTask(
                "Test", "Description", Priority.HOCH, null);

        assertNull(task.getDueDate());
    }

    // Akzeptanzkriterium: Nicht vorhandene Aufgaben können nicht bearbeitet werden.
    @Test
    void shouldNotUpdateMissingTask() {
        when(repository.findById("unknown"))
                .thenReturn(Optional.empty());

        assertTrue(service.updateTask(
                "unknown", "New", "Description",
                Priority.HOCH, null, TaskStatus.OFFEN
        ).isEmpty());

        verify(repository, never()).update(any(Task.class));
    }

    // Akzeptanzkriterium: Eine fehlgeschlagene Änderung wird nicht als erfolgreich gemeldet.
    @Test
    void shouldHandleFailedUpdate() {
        Task task = new Task(
                "1", "Old", "Description",
                Priority.MITTEL, null,
                TaskStatus.OFFEN, LocalDateTime.now());

        when(repository.findById("1"))
                .thenReturn(Optional.of(task));
        when(repository.update(task)).thenReturn(false);

        assertTrue(service.updateTask(
                "1", "New", "Description",
                Priority.HOCH, LocalDate.now(),
                TaskStatus.IN_BEARBEITUNG
        ).isEmpty());

        verify(repository).update(task);
    }

    // Akzeptanzkriterium: Aufgaben können gefiltert werden.
    @Test
    void shouldPassFilterToRepository() {
        TaskFilterCriteria criteria = new TaskFilterCriteria();

        when(repository.findAll(criteria))
                .thenReturn(List.of());

        assertTrue(service.getAllTasks(criteria).isEmpty());
        verify(repository).findAll(criteria);
    }

    // Akzeptanzkriterium: Nicht vorhandene Aufgaben können nicht gelöscht werden.
    @Test
    void shouldHandleFailedDelete() {
        when(repository.deleteById("unknown"))
                .thenReturn(false);

        assertFalse(service.deleteTask("unknown"));
        verify(repository).deleteById("unknown");
    }
}
