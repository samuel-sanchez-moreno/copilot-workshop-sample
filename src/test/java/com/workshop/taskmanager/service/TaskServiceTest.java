package com.workshop.taskmanager.service;

import com.workshop.taskmanager.model.Task;
import com.workshop.taskmanager.model.TaskStatus;
import com.workshop.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(new TaskRepository());
    }

    @Test
    void createTask_setsIdAndDefaults() {
        Task task = new Task();
        task.setTitle("Write tests");
        task.setDescription("Add unit tests for the service layer");

        Task created = taskService.createTask(task);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Write tests");
        assertThat(created.getDescription()).isEqualTo("Add unit tests for the service layer");
        assertThat(created.getStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(created.getCreatedAt()).isNotNull();
    }

    @Test
    void createTask_respectsProvidedStatus() {
        Task task = new Task();
        task.setTitle("Urgent fix");
        task.setStatus(TaskStatus.IN_PROGRESS);

        Task created = taskService.createTask(task);

        assertThat(created.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void getAllTasks_returnsAllCreatedTasks() {
        taskService.createTask(newTask("Task 1"));
        taskService.createTask(newTask("Task 2"));
        taskService.createTask(newTask("Task 3"));

        assertThat(taskService.getAllTasks()).hasSize(3);
    }

    @Test
    void getTaskById_returnsTask_whenExists() {
        Task created = taskService.createTask(newTask("Find me"));

        Optional<Task> found = taskService.getTaskById(created.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Find me");
    }

    @Test
    void getTaskById_returnsEmpty_whenNotFound() {
        Optional<Task> found = taskService.getTaskById("nonexistent-id");

        assertThat(found).isEmpty();
    }

    @Test
    void updateTask_updatesFields() {
        Task created = taskService.createTask(newTask("Original title"));

        Task updates = new Task();
        updates.setTitle("Updated title");
        updates.setStatus(TaskStatus.DONE);

        Optional<Task> updated = taskService.updateTask(created.getId(), updates);

        assertThat(updated).isPresent();
        assertThat(updated.get().getTitle()).isEqualTo("Updated title");
        assertThat(updated.get().getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void updateTask_returnsEmpty_whenNotFound() {
        Task updates = new Task();
        updates.setTitle("Doesn't matter");

        Optional<Task> result = taskService.updateTask("nonexistent", updates);

        assertThat(result).isEmpty();
    }

    @Test
    void deleteTask_returnsTrue_whenExists() {
        Task created = taskService.createTask(newTask("Delete me"));

        assertThat(taskService.deleteTask(created.getId())).isTrue();
        assertThat(taskService.getTaskById(created.getId())).isEmpty();
    }

    @Test
    void deleteTask_returnsFalse_whenNotFound() {
        assertThat(taskService.deleteTask("nonexistent")).isFalse();
    }

    private Task newTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        return task;
    }
}
