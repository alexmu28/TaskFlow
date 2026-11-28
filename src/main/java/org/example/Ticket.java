package org.example;

public class Ticket {
    private String title;
    private String description;
    private TicketStatus status;
    private Priority priority;

    public Ticket(String title, String description, TicketStatus status, Priority priority) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
    }

    public void changePriority(Priority newPriority) {
        this.priority = newPriority;
    }

    public void startProgress() {
        if (this.status == TicketStatus.CERRADO) {
            System.out.println("No se puede iniciar un ticket cerrado");
        } else {
            this.status = TicketStatus.EN_PROGRESO;
        }
    }

    public void close() {
        this.status = TicketStatus.CERRADO;
    }
    public String getTitle() {
        return title;
    }

    public String getDescription(){
        return description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }
}

