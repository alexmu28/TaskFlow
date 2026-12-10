package com.taskflow.backend.controller;

import com.taskflow.backend.model.Task;
import com.taskflow.backend.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.taskflow.backend.model.TaskStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import com.taskflow.backend.model.TaskPriority;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:5173")

public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    public record AssignUserRequest(Long userId) {
    }

    public record AssignProjectRequest(Long projectId) {
    }

    @PatchMapping("/{id}/project")
    public Task assignProject(@PathVariable Long id, @RequestBody AssignProjectRequest request) {
        if (request.projectId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID del proyecto es obligatorio");
        }
        return taskService.assignProject(id, request.projectId());
    }

    @PatchMapping("/{id}/assignee")
    public Task assignUser(@PathVariable Long id, @RequestBody AssignUserRequest request) {
        if (request.userId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID del usuario es obligatorio");
        }
        return taskService.assignUser(id, request.userId());
    }

    @DeleteMapping("/{id}/assignees/{userId}")
    public Task removeAssignee(@PathVariable Long id, @PathVariable Long userId) {
        return taskService.removeAssignee(id, userId);
    }

    @GetMapping
    public List<Task> getTasks() {
        return taskService.getTasks();
    }

    public record CreateTaskRequest(String title, String description, Long projectId) {
    }

    @PostMapping
    public Task createTask(@RequestBody CreateTaskRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El título no puede estar vacío"
            );
        }

        return taskService.createTask(
                request.title(),
                request.description(),
                request.projectId()
        );
    }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return taskService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tarea no encontrada"
                ));
    }

    @PutMapping("/{id}")
    public Task updateTask(
            @PathVariable Long id,
            @RequestBody CreateTaskRequest request
    ) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El título no puede estar vacío"
            );
        }

        return taskService.updateTitle(id, request.title())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tarea no encontrada"
                ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (!taskService.deleteById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Tarea no encontrada"
            );
        }

        return ResponseEntity.noContent().build();
    }

    public record UpdateStatusRequest(TaskStatus status) {
    }

    @PatchMapping("/{id}/status")
    public Task updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusRequest request
    ) {
        if (request.status() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado es obligatorio"
            );
        }

        return taskService.updateStatus(id, request.status())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tarea no encontrada"
                ));
    }

    public record UpdatePriorityRequest(TaskPriority priority) {
    }

    @PatchMapping("/{id}/priority")
    public Task updatePriority(
            @PathVariable Long id,
            @RequestBody UpdatePriorityRequest request
    ) {
        if (request.priority() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La prioridad es obligatoria"
            );
        }

        return taskService.updatePriority(id, request.priority())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tarea no encontrada"
                ));
    }

    public record UpdateDueDateRequest(LocalDate dueDate) {
    }

    @PatchMapping("/{id}/due-date")
    public Task updateDueDate(
            @PathVariable Long id,
            @RequestBody UpdateDueDateRequest request
    ) {
        if (request.dueDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha límite es obligatoria"
            );
        }

        return taskService.updateDueDate(id, request.dueDate())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tarea no encontrada"
                ));
    }

    @GetMapping("/by-project/{projectId}")
    public List<Task> getTasksByProject(@PathVariable Long projectId) {
        return taskService.getTasksByProject(projectId);
    }
}
