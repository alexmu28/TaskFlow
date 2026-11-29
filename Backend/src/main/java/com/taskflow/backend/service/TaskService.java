package com.taskflow.backend.service;

import com.taskflow.backend.model.Task;
import com.taskflow.backend.repository.TaskRepository;
import org.springframework.stereotype.Service;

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

    public Task createTask(String title) {
        Task task = new Task(null, title);
        return taskRepository.save(task);
    }

    public Optional<Task> updateTitle(Long id, String title) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    Task updatedTask = new Task(existingTask.getId(), title);
                    return taskRepository.save(updatedTask);
                });
    }

    public boolean deleteById(Long id) {
        if (!taskRepository.existsById(id)) {
            return false;
        }

        taskRepository.deleteById(id);
        return true;
    }
}