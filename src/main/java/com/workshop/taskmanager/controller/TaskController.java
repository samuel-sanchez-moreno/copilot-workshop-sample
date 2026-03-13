package com.workshop.taskmanager.controller;

import com.workshop.taskmanager.model.Task;
import com.workshop.taskmanager.service.TaskService;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.Map;

public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    public void getAllTasks(Context ctx) {
        ctx.json(taskService.getAllTasks());
    }

    public void getTaskById(Context ctx) {
        String id = ctx.pathParam("id");
        taskService.getTaskById(id)
                .ifPresentOrElse(
                        ctx::json,
                        () -> ctx.status(HttpStatus.NOT_FOUND)
                                .json(Map.of("error", "Task not found"))
                );
    }

    public void createTask(Context ctx) {
        Task task = ctx.bodyAsClass(Task.class);

        if (task.getTitle() == null || task.getTitle().isBlank()) {
            ctx.status(HttpStatus.BAD_REQUEST)
                    .json(Map.of("error", "Title is required"));
            return;
        }

        Task created = taskService.createTask(task);
        ctx.status(HttpStatus.CREATED).json(created);
    }

    public void updateTask(Context ctx) {
        String id = ctx.pathParam("id");
        Task updates = ctx.bodyAsClass(Task.class);

        taskService.updateTask(id, updates)
                .ifPresentOrElse(
                        ctx::json,
                        () -> ctx.status(HttpStatus.NOT_FOUND)
                                .json(Map.of("error", "Task not found"))
                );
    }

    public void deleteTask(Context ctx) {
        String id = ctx.pathParam("id");
        if (taskService.deleteTask(id)) {
            ctx.status(HttpStatus.NO_CONTENT);
        } else {
            ctx.status(HttpStatus.NOT_FOUND)
                    .json(Map.of("error", "Task not found"));
        }
    }

    public void healthCheck(Context ctx) {
        ctx.json(Map.of("status", "UP"));
    }
}
