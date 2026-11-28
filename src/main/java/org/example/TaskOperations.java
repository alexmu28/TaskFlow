package org.example;

import java.util.List;

public interface TaskOperations {
    boolean addTask(Task task);

    Task findById(String id);

    boolean updateTitle(String id, String newTitle);

    boolean removeById(String id);

    List<Task> getTasks();
}