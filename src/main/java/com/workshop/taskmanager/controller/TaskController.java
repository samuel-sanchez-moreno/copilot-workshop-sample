package com.workshop.taskmanager.controller;

import com.workshop.taskmanager.model.Task;
import com.workshop.taskmanager.service.TaskService;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.openapi.*;

import java.util.Map;

public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @OpenApi(
        summary = "Get all tasks",
        operationId = "getAllTasks",
        tags = {"Tasks"},
        responses = {
            @OpenApiResponse(status = "200", content = @OpenApiContent(from = Task[].class))
        },
        path = "/tasks",
        methods = HttpMethod.GET
    )
    public void getAllTasks(Context ctx) {
        ctx.json(taskService.getAllTasks());
    }

    @OpenApi(
        summary = "Get task by ID",
        operationId = "getTaskById",
        tags = {"Tasks"},
        pathParams = @OpenApiParam(name = "id", description = "Task ID", required = true),
        responses = {
            @OpenApiResponse(status = "200", content = @OpenApiContent(from = Task.class)),
            @OpenApiResponse(status = "404", description = "Task not found")
        },
        path = "/tasks/{id}",
        methods = HttpMethod.GET
    )
    public void getTaskById(Context ctx) {
        String id = ctx.pathParam("id");
        taskService.getTaskById(id)
                .ifPresentOrElse(
                        ctx::json,
                        () -> ctx.status(HttpStatus.NOT_FOUND)
                                .json(Map.of("error", "Task not found"))
                );
    }

    @OpenApi(
        summary = "Create a new task",
        operationId = "createTask",
        tags = {"Tasks"},
        requestBody = @OpenApiRequestBody(content = @OpenApiContent(from = Task.class)),
        responses = {
            @OpenApiResponse(status = "201", content = @OpenApiContent(from = Task.class)),
            @OpenApiResponse(status = "400", description = "Title is required")
        },
        path = "/tasks",
        methods = HttpMethod.POST
    )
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

    @OpenApi(
        summary = "Update a task",
        operationId = "updateTask",
        tags = {"Tasks"},
        pathParams = @OpenApiParam(name = "id", description = "Task ID", required = true),
        requestBody = @OpenApiRequestBody(content = @OpenApiContent(from = Task.class)),
        responses = {
            @OpenApiResponse(status = "200", content = @OpenApiContent(from = Task.class)),
            @OpenApiResponse(status = "404", description = "Task not found")
        },
        path = "/tasks/{id}",
        methods = HttpMethod.PUT
    )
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

    @OpenApi(
        summary = "Delete a task",
        operationId = "deleteTask",
        tags = {"Tasks"},
        pathParams = @OpenApiParam(name = "id", description = "Task ID", required = true),
        responses = {
            @OpenApiResponse(status = "204", description = "Task deleted"),
            @OpenApiResponse(status = "404", description = "Task not found")
        },
        path = "/tasks/{id}",
        methods = HttpMethod.DELETE
    )
    public void deleteTask(Context ctx) {
        String id = ctx.pathParam("id");
        if (taskService.deleteTask(id)) {
            ctx.status(HttpStatus.NO_CONTENT);
        } else {
            ctx.status(HttpStatus.NOT_FOUND)
                    .json(Map.of("error", "Task not found"));
        }
    }

    @OpenApi(
        summary = "Health check",
        operationId = "healthCheck",
        tags = {"Health"},
        responses = {
            @OpenApiResponse(status = "200", description = "Service is up")
        },
        path = "/health",
        methods = HttpMethod.GET
    )
    public void healthCheck(Context ctx) {
        ctx.json(Map.of("status", "UP"));
    }
}
