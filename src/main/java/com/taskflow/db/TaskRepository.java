package com.taskflow.db;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import com.taskflow.model.Task;
import com.taskflow.model.TaskFilterCriteria;
import com.taskflow.model.TaskStatistics;

public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(String userId, String id);
    List<Task> findAll(String userId, TaskFilterCriteria criteria);
    boolean update(String userId, Task task);
    boolean deleteById(String userId, String id);
    TaskStatistics getStatistics(String userId);
    Path exportBackupToJson(String userId, Path directory);
    void restoreFromJson(String userId, Path backupFile);
}
