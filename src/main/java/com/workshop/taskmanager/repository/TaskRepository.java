package com.workshop.taskmanager.repository;

import com.workshop.taskmanager.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class TaskRepository {

    private final Map<String, Task> tasks = new ConcurrentHashMap<>();

    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    public Optional<Task> findById(String id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task save(Task task) {
        tasks.put(task.getId(), task);
        return task;
    }

    public boolean deleteById(String id) {
        return tasks.remove(id) != null;
    }

    public boolean existsById(String id) {
        return tasks.containsKey(id);
    }
}
