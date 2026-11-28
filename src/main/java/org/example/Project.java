package org.example;


public class Project {
    private String name;
    private TaskManager taskManager = new TaskManager();

    public Project(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean addTask(Task task) {
        return taskManager.addTask(task);
    }

    public int getTotalTasks() {
        return taskManager.getTotalTasks();
    }

    public TaskManager getTaskManager() {
        return taskManager;
    }
}