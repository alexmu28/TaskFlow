package org.example;

import java.util.ArrayList;
import java.util.List;

public class TicketManager {
    private List<Ticket> tickets = new ArrayList<>();

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
    }

    public int getTotalTickets() {
        return tickets.size();
    }

    public int countOpenTickets() {
        int openCount = 0;

        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.ABIERTO) {
                openCount++;
            }
        }

        return openCount;
    }

    public Ticket findByTitle(String title) {
        for (Ticket ticket : tickets) {
            if (ticket.getTitle().equalsIgnoreCase(title)) {
                return ticket;
            }
        }

        return null;
    }
}