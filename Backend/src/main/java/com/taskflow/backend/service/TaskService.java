package com.taskflow.backend.service;

import com.taskflow.backend.model.Task;
import com.taskflow.backend.repository.TaskRepository;
import org.springframework.stereotype.Service;
import com.taskflow.backend.model.TaskStatus;
import com.taskflow.backend.model.TaskPriority;
import java.time.LocalDate;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    public Task createTask(String title, String description) {
        Task task = new Task(title, description);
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
}