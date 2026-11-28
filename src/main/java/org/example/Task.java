package org.example;
import java.time.LocalDate;

public class Task {
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private User assignee;
    private LocalDate dueDate;
    private String id;


    public Task(String id, String title, String description, TaskStatus status, Priority priority) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
    }

    public boolean isOverdue() {
        return dueDate != null
                && dueDate.isBefore(LocalDate.now())
                && status != TaskStatus.CERRADO;
    }

    public void assignTo(User user) {
        this.assignee = user;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void changeTitle(String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            System.out.println("El título no puede estar vacío.");
            return;
        }

        this.title = newTitle;
    }

    public void changePriority(Priority newPriority) {
        this.priority = newPriority;
    }

    public void startProgress() {
        if (this.status == TaskStatus.CERRADO) {
            System.out.println("No se puede iniciar, tarea cerrada");
        } else {
            this.status = TaskStatus.EN_PROGRESO;
        }
    }

    public void close() {
        this.status = TaskStatus.CERRADO;
    }
    public String getTitle() {
        return title;
    }

    public String getDescription(){
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public String getId() {
        return id;
    }
}

