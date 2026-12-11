package com.raghav.eventticketplatform.Service;

import com.raghav.eventticketplatform.Entity.Events;
import com.raghav.eventticketplatform.Entity.Ticket;
import com.raghav.eventticketplatform.Entity.TicketStatus;
import com.raghav.eventticketplatform.Entity.TicketType;
import com.raghav.eventticketplatform.Entity.TicketValidation;
import com.raghav.eventticketplatform.Repo.TicketRepo;
import com.raghav.eventticketplatform.Repo.TicketTypeRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketPurchaseService {
    private final TicketRepo ticketRepo;
    private final TicketTypeRepo ticketTypeRepo;

    /**
     * Purchases one ticket while holding a database write lock on the ticket type.
     * The inventory decrement and ticket insert commit or roll back together.
     */
    @Transactional
    public Ticket purchaseTicket(Long eventId, Long ticketTypeId, String attendeeUsername) {
        TicketType ticketType = ticketTypeRepo.findByTicketTypeIdForUpdate(ticketTypeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ticket type not found"));

        Events event = ticketType.getEvent();
        if (event == null || !event.getEventId().equals(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Ticket type does not belong to this event");
        }

        if (ticketType.getRemaining() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tickets sold out");
        }

        // The row lock prevents another purchase transaction from reading stale stock.
        ticketType.setRemaining(ticketType.getRemaining() - 1);

        Ticket ticket = new Ticket();
        ticket.setEvent(event);
        ticket.setTicketType(ticketType);
        ticket.setAttendeeUsername(attendeeUsername);
        ticket.setTicketStatus(TicketStatus.UNUSED);
        ticket.setPurchasedAt(LocalDateTime.now());
        ticket.setTicketCode(UUID.randomUUID().toString());

        // Both the stock update and ticket insert are part of this transaction.
        return ticketRepo.save(ticket);
    }

    public Ticket createTiceket(Ticket ticket) {
        return ticketRepo.save(ticket);
    }

    public List<Ticket> getTicketByAttendeeUsername(String username) {
        return ticketRepo.findByAttendeeUsername(username);
    }

    public Ticket getTicketByTicketCode(String ticketCode) {
        return ticketRepo.findTicketByTicketCode(ticketCode);
    }

    public List<TicketValidation> getvalidTickets() {
        return ticketRepo.getTicketByTicketStatus(TicketStatus.VALIDATED);
    }
}
