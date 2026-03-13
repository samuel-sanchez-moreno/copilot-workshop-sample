package com.workshop.taskmanager.service;

import com.workshop.taskmanager.model.Task;
import com.workshop.taskmanager.model.TaskStatus;
import com.workshop.taskmanager.repository.TaskRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> getAllTasks() {
        return repository.findAll();
    }

    public Optional<Task> getTaskById(String id) {
        return repository.findById(id);
    }

    public Task createTask(Task task) {
        task.setId(UUID.randomUUID().toString());
        task.setCreatedAt(Instant.now());
        if (task.getStatus() == null) {
            task.setStatus(TaskStatus.TODO);
        }
        return repository.save(task);
    }

    public Optional<Task> updateTask(String id, Task updates) {
        return repository.findById(id).map(existing -> {
            if (updates.getTitle() != null) {
                existing.setTitle(updates.getTitle());
            }
            if (updates.getDescription() != null) {
                existing.setDescription(updates.getDescription());
            }
            if (updates.getStatus() != null) {
                existing.setStatus(updates.getStatus());
            }
            return repository.save(existing);
        });
    }

    public boolean deleteTask(String id) {
        return repository.deleteById(id);
    }
}
