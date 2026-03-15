package com.workshop.taskmanager;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.workshop.taskmanager.controller.TaskController;
import com.workshop.taskmanager.repository.TaskRepository;
import com.workshop.taskmanager.service.TaskService;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;

public class App {

    public static Javalin createApp() {
        TaskRepository repository = new TaskRepository();
        TaskService service = new TaskService(repository);
        TaskController controller = new TaskController(service);

        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson().updateMapper(mapper -> {
                mapper.registerModule(new JavaTimeModule());
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            }));

            config.registerPlugin(new OpenApiPlugin(openApiConfig ->
                openApiConfig.withDefinitionConfiguration((version, definition) ->
                    definition.withInfo(info -> {
                        info.setTitle("Task Manager API");
                        info.setVersion("1.0.0");
                        info.setDescription("A simple task management REST API");
                    })
                )
            ));
            config.registerPlugin(new SwaggerPlugin());
        });

        // Task CRUD endpoints
        app.get("/tasks", controller::getAllTasks);
        app.get("/tasks/{id}", controller::getTaskById);
        app.post("/tasks", controller::createTask);
        app.put("/tasks/{id}", controller::updateTask);
        app.delete("/tasks/{id}", controller::deleteTask);

        // Health check
        app.get("/health", controller::healthCheck);

        return app;
    }

    public static void main(String[] args) {
        Javalin app = createApp();
        app.start(7070);
        System.out.println("Task Manager API running on http://localhost:7070");
    }
}
