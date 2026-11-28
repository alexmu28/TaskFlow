package org.example;

public class Main {
    public static void main(String[] args) {
        Ticket ticket = new Ticket(
                "No puedo iniciar sesión",
                "El usuario recibe un error al ingresar.",
                TicketStatus.ABIERTO,
                Priority.ALTA
        );

        System.out.println("Título: " + ticket.getTitle());
        System.out.println("Descripción: " + ticket.getDescription());
        System.out.println("Estado: " + ticket.getStatus());
        System.out.println("Prioridad: " + ticket.getPriority());

        ticket.changePriority(Priority.URGENTE);
        System.out.println("Prioridad actual: " + ticket.getPriority());

        ticket.startProgress();
        System.out.println("Estado en progreso: " + ticket.getStatus());

        ticket.close();
        ticket.startProgress();
        System.out.println("Estado final: " + ticket.getStatus());
    }
}