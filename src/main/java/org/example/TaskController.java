package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

    private final List<Task> tasks = new CopyOnWriteArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @GetMapping
    public List<Task> getTasks() {

        logger.info("Task list requested: count={}", tasks.size());
        logger.debug("DEBUG: Current task count={}", tasks.size());

        return tasks;
    }

    @GetMapping("/summary")
    public TaskSummary getSummary() {
        List<Task> snapshot = List.copyOf(tasks);
        int total = snapshot.size();
        int completed = (int) snapshot.stream()
                .filter(Task::isCompleted)
                .count();
        int pending = total - completed;

        logger.info("Task summary requested: total={}, completed={}, pending={}",
                total, completed, pending);

        return new TaskSummary(total, completed, pending);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task createTask(@RequestBody TaskRequest request) {

        if (request.title() == null || request.title().trim().isEmpty()) {

            logger.warn("Task creation rejected: title cannot be empty");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Task title cannot be empty."
            );
        }

        Task task = new Task(
                nextId.getAndIncrement(),
                request.title().trim()
        );

        tasks.add(task);

        logger.info("Task created: id={}, title={}",
                task.getId(), task.getTitle());

        return task;
    }

    @PostMapping("/{id}/toggle")
    public Task toggleTask(@PathVariable long id) {

        Task task = tasks.stream()
                .filter(existingTask -> existingTask.getId() == id)
                .findFirst()
                .orElseThrow(() -> {
                    logger.warn("Task completion failed: id={} not found", id);

                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Task not found."
                    );
                });

        task.toggleCompleted();

        logger.info("Task completion changed: id={}, completed={}",
                task.getId(), task.isCompleted());

        return task;
    }

    @DeleteMapping("/completed")
    public int clearCompletedTasks() {

        int previousCount = tasks.size();

        tasks.removeIf(Task::isCompleted);

        int removedCount = previousCount - tasks.size();

        logger.info("Cleared completed tasks: removed={}, remaining={}",
                removedCount, tasks.size());

        return removedCount;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable long id) {

        boolean removed = tasks.removeIf(
                task -> task.getId() == id
        );

        if (!removed) {

            logger.warn("Task deletion failed: id={} not found", id);

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task not found."
            );
        }

        logger.info("Task deleted successfully: id={}", id);
    }

    public record TaskSummary(int total, int completed, int pending) {
    }

    public record TaskRequest(String title) {
    }
}
