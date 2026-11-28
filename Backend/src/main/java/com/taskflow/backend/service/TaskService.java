package com.taskflow.backend.service;

import com.taskflow.backend.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {
    private long nextId = 3;

    private final List<Task> tasks = new ArrayList<>(
            List.of(
                    new Task(1L, "Diseñar pantalla de inicio"),
                    new Task(2L, "Crear API de tareas")
            )
    );

    public synchronized Task createTask(String title) {
        Task task = new Task(nextId++, title);
        tasks.add(task);
        return task;
    }

    public List<Task> getTasks() {
        return List.copyOf(tasks);
    }

    public Optional<Task> findById(Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst();
    }

    public synchronized Optional<Task> updateTitle(Long id, String title) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(id)) {
                Task updatedTask = new Task(id, title);
                tasks.set(i, updatedTask);
                return Optional.of(updatedTask);
            }
        }

        return Optional.empty();
    }
}