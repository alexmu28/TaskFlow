package org.example;

import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private List<Task> tasks = new ArrayList<>();

    public void addTask(Task task) {
        tasks.add(task);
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