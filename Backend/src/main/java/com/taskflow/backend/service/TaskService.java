package com.taskflow.backend.service;

import com.taskflow.backend.model.Task;
import com.taskflow.backend.model.Project;
import com.taskflow.backend.model.User;
import com.taskflow.backend.repository.TaskRepository;
import com.taskflow.backend.repository.ProjectRepository;
import com.taskflow.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.taskflow.backend.model.TaskStatus;
import com.taskflow.backend.model.TaskPriority;
import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    public Task assignProject(Long taskId, Long projectId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarea no encontrada"));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proyecto no encontrado"));
        task.setProject(project);
        return taskRepository.save(task);
    }

    @Transactional
    public Task assignUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarea no encontrada"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (task.getAssignees().stream().noneMatch(existing -> existing.getId().equals(userId))) {
            task.getAssignees().add(user);
        }
        task.setAssignee(user);
        return taskRepository.save(task);
    }

    @Transactional
    public Task removeAssignee(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarea no encontrada"));
        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        task.getAssignees().removeIf(user -> user.getId().equals(userId));
        if (task.getAssignee() != null && task.getAssignee().getId().equals(userId)) {
            task.setAssignee(task.getAssignees().stream().findFirst().orElse(null));
        }
        return taskRepository.save(task);
    }

    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    public Task createTask(String title, String description, Long projectId) {
        Task task = new Task(title, description);

        if (projectId != null) {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Proyecto no encontrado"
                    ));
            task.setProject(project);
        }

        return taskRepository.save(task);
    }

    public Optional<Task> updateTitle(Long id, String title) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    existingTask.setTitle(title);
                    return taskRepository.save(existingTask);
                });
    }

    public boolean deleteById(Long id) {
        if (!taskRepository.existsById(id)) {
            return false;
        }

        taskRepository.deleteById(id);
        return true;
    }

    public Optional<Task> updateStatus(Long id, TaskStatus status) {
        return taskRepository.findById(id)
                .map(task -> {
                    task.setStatus(status);
                    return taskRepository.save(task);
                });
    }

    public Optional<Task> updatePriority(Long id, TaskPriority priority) {
        return taskRepository.findById(id)
                .map(task -> {
                    task.setPriority(priority);
                    return taskRepository.save(task);
                });
    }

    public Optional<Task> updateDueDate(Long id, LocalDate dueDate) {
        return taskRepository.findById(id)
                .map(task -> {
                    task.setDueDate(dueDate);
                    return taskRepository.save(task);
                });
    }

    public List<Task> getTasksByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Proyecto no encontrado"
            );
        }

        return taskRepository.findByProjectId(projectId);
    }
}
