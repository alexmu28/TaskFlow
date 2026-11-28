package org.example;

import java.util.ArrayList;
import java.util.List;

public class TaskManager implements TaskOperations {
    private List<Task> tasks = new ArrayList<>();

    public boolean removeTask(Task task) {
        return tasks.remove(task);
    }

    @Override
    public List<Task> getTasks() {
        return new ArrayList<>(tasks);
    }

    @Override
    public Task findById(String id) {
        for (Task task : tasks) {
            if (task.getId() != null && task.getId().equals(id)) {
                return task;
            }
        }

        return null;
    }

    @Override
    public boolean addTask(Task task) {
        if (task == null || task.getId() == null || task.getId().isBlank()) {
            return false;
        }

        if (findById(task.getId()) != null) {
            return false;
        }

        tasks.add(task);
        return true;
    }

    @Override
    public boolean removeById(String id) {
        Task task = findById(id);

        if (task == null) {
            return false;
        }

        return tasks.remove(task);
    }

    @Override
    public boolean updateTitle(String id, String newTitle) {
        Task task = findById(id);

        if (task == null || newTitle == null || newTitle.isBlank()) {
            return false;
        }

        task.changeTitle(newTitle);
        return true;
    }

    public int getTotalTasks() {
        return tasks.size();
    }

    public int countOpenTasks() {
        int openCount = 0;

        for (Task task : tasks) {
            if (task.getStatus() == TaskStatus.ABIERTO) {
                openCount++;
            }
        }

        return openCount;
    }

    public Task findByTitle(String title) {
        for (Task task : tasks) {
            if (task.getTitle().equalsIgnoreCase(title)) {
                return task;
            }
        }

        return null;
    }
}