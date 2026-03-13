package com.workshop.taskmanager.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.workshop.taskmanager.App;
import com.workshop.taskmanager.model.Task;
import com.workshop.taskmanager.model.TaskStatus;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TaskApiIntegrationTest {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private final Javalin app = App.createApp();

    @Test
    void healthCheck_returnsUp() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/health");

            assertThat(response.code()).isEqualTo(200);
            assertThat(response.body().string()).contains("\"status\":\"UP\"");
        });
    }

    @Test
    void createAndGetTask() throws IOException {
        JavalinTest.test(app, (server, client) -> {
            // Create a task
            var createResponse = client.post("/tasks",
                    Map.of("title", "Integration test task", "description", "Testing the full API"));
            assertThat(createResponse.code()).isEqualTo(201);

            Task created = MAPPER.readValue(createResponse.body().string(), Task.class);
            assertThat(created.getId()).isNotNull();
            assertThat(created.getTitle()).isEqualTo("Integration test task");
            assertThat(created.getStatus()).isEqualTo(TaskStatus.TODO);

            // Get it back by ID
            var getResponse = client.get("/tasks/" + created.getId());
            assertThat(getResponse.code()).isEqualTo(200);

            Task fetched = MAPPER.readValue(getResponse.body().string(), Task.class);
            assertThat(fetched.getId()).isEqualTo(created.getId());
        });
    }

    @Test
    void listTasks_returnsAllTasks() {
        JavalinTest.test(app, (server, client) -> {
            client.post("/tasks", Map.of("title", "Task A"));
            client.post("/tasks", Map.of("title", "Task B"));

            var response = client.get("/tasks");
            assertThat(response.code()).isEqualTo(200);
            assertThat(response.body().string()).contains("Task A", "Task B");
        });
    }

    @Test
    void createTask_withoutTitle_returns400() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.post("/tasks", Map.of("description", "No title provided"));

            assertThat(response.code()).isEqualTo(400);
            assertThat(response.body().string()).contains("Title is required");
        });
    }

    @Test
    void getTask_notFound_returns404() {
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/tasks/nonexistent-id");

            assertThat(response.code()).isEqualTo(404);
        });
    }

    @Test
    void updateTask_changesFields() throws IOException {
        JavalinTest.test(app, (server, client) -> {
            // Create
            var createResponse = client.post("/tasks", Map.of("title", "Original"));
            Task created = MAPPER.readValue(createResponse.body().string(), Task.class);

            // Update
            var updateResponse = client.put("/tasks/" + created.getId(),
                    Map.of("title", "Updated", "status", "DONE"));
            assertThat(updateResponse.code()).isEqualTo(200);

            Task updated = MAPPER.readValue(updateResponse.body().string(), Task.class);
            assertThat(updated.getTitle()).isEqualTo("Updated");
            assertThat(updated.getStatus()).isEqualTo(TaskStatus.DONE);
        });
    }

    @Test
    void deleteTask_removesTask() {
        JavalinTest.test(app, (server, client) -> {
            // Create
            var createResponse = client.post("/tasks", Map.of("title", "To delete"));
            assertThat(createResponse.code()).isEqualTo(201);

            Task created = MAPPER.readValue(createResponse.body().string(), Task.class);

            // Delete
            var deleteResponse = client.delete("/tasks/" + created.getId());
            assertThat(deleteResponse.code()).isEqualTo(204);

            // Verify gone
            var getResponse = client.get("/tasks/" + created.getId());
            assertThat(getResponse.code()).isEqualTo(404);
        });
    }
}
