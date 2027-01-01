
package com.tasks;

import java.time.LocalDateTime;
import java.util.List;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> list() {
        return repository.findAll();
    }

    public Task get(long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Task not found: " + id));
    }

    public Task add(String title, String description,
                    Task.Priority priority) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        long id = repository.findAll().stream()
            .mapToLong(Task::getId)
            .max()
            .orElse(0) + 1;

        LocalDateTime now = LocalDateTime.now();

        Task task = new Task(
            id,
            title.trim(),
            description == null ? "" : description,
            Task.Status.TODO,
            priority,
            now,
            now
        );

        repository.save(task);

        return task;
    }

    public Task update(long id, String title,
                       String description,
                       Task.Status status,
                       Task.Priority priority) {

        Task task = get(id);

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        task.update(
            title.trim(),
            description == null ? "" : description,
            status,
            priority
        );

        repository.save(task);

        return task;
    }

    public Task complete(long id) {

        Task task = get(id);

        task.update(
            task.getTitle(),
            task.getDescription(),
            Task.Status.DONE,
            task.getPriority()
        );

        repository.save(task);

        return task;
    }

    public void delete(long id) {
        get(id);
        repository.deleteById(id);
    }
}