package org.example;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Ticket ticket = new Ticket(
                "No puedo iniciar sesión",
                "El usuario recibe un error al ingresar.",
                TicketStatus.ABIERTO,
                Priority.ALTA
        );

        Ticket secondTicket = new Ticket(
                "Error al generar reporte",
                "El reporte de ventas no se descarga.",
                TicketStatus.ABIERTO,
                Priority.MEDIA
        );

        TicketManager manager = new TicketManager();

        manager.addTicket(ticket);
        manager.addTicket(secondTicket);

        System.out.println("Total de tickets: " + manager.getTotalTickets());
        System.out.println("Tickets abiertos: " + manager.countOpenTickets());

        List<Ticket> tickets = new ArrayList<>();

        tickets.add(ticket);
        tickets.add(secondTicket);

        for (Ticket currentTicket : tickets) {
            System.out.println("Título: " + currentTicket.getTitle());
            System.out.println("Estado: " + currentTicket.getStatus());
            System.out.println("Prioridad: " + currentTicket.getPriority());
            System.out.println("--------------------");
        }
        System.out.println("Tickets abiertos:");

        for (Ticket currentTicket : tickets) {
            if (currentTicket.getStatus() == TicketStatus.ABIERTO) {
                System.out.println(currentTicket.getTitle());
            }
        }

        Ticket foundTicket = manager.findByTitle("Error al generar reporte");

        if (foundTicket != null) {
            System.out.println("Ticket encontrado: " + foundTicket.getTitle());
        } else {
            System.out.println("Ticket no encontrado");
        }

    }
}