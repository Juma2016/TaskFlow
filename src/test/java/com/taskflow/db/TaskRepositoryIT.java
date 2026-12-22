package com.taskflow.db;

import com.taskflow.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskRepositoryIT {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndReloadAllTaskFields() {
        String url = "jdbc:sqlite:" +
                tempDir.resolve("tasks.db").toAbsolutePath();

        var repository = new SqliteTaskRepository(
                new DatabaseManager(url));

        Task task = new Task(
                "test-1",
                "Test Task",
                "Test Description",
                Priority.HOCH,
                LocalDateTime.of(2027, 1, 15, 10, 0),
                TaskStatus.OFFEN,
                LocalDateTime.of(2026, 12, 22, 10, 0)
        );

        repository.save(task);

        var reopened = new SqliteTaskRepository(
                new DatabaseManager(url));

        Task loaded = reopened.findById(task.getId())
                .orElseThrow();

        assertAll(
                () -> assertEquals(task.getId(), loaded.getId()),
                () -> assertEquals(task.getTitle(), loaded.getTitle()),
                () -> assertEquals(task.getDescription(), loaded.getDescription()),
                () -> assertEquals(task.getPriority(), loaded.getPriority()),
                () -> assertEquals(task.getStatus(), loaded.getStatus()),
                () -> assertEquals(task.getDueDate(), loaded.getDueDate()),
                () -> assertEquals(task.getCreatedAt(), loaded.getCreatedAt())
        );
    }

    @Test
    void shouldSaveStatusHistory() {
        var repository = new SqliteTaskRepository(
                new DatabaseManager("jdbc:sqlite:" +
                        tempDir.resolve("history.db").toAbsolutePath()));

        Task task = new Task(
                "test-2", "History Test", "Description",
                Priority.MITTEL, null,
                TaskStatus.OFFEN, LocalDateTime.now());

        repository.save(task);

        task.setStatus(TaskStatus.IN_BEARBEITUNG);
        assertTrue(repository.update(task));

        Task loaded = repository.findById(task.getId())
                .orElseThrow();

        assertEquals(TaskStatus.IN_BEARBEITUNG, loaded.getStatus());
        assertEquals(2, loaded.getHistory().size());

        var change = loaded.getHistory().get(1);

        assertEquals(TaskStatus.OFFEN, change.getOldStatus());
        assertEquals(TaskStatus.IN_BEARBEITUNG, change.getNewStatus());
        assertNotNull(change.getChangedAt());
    }
}
