package com.raghav.eventticketplatform.Controller;

import com.raghav.eventticketplatform.Entity.Ticket;
import com.raghav.eventticketplatform.Service.RoleCheckService;
import com.raghav.eventticketplatform.Service.TicketPurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TicketPurchaseController {

    private final TicketPurchaseService ticketPurchaseService;
    private final RoleCheckService roleCheckService;

    @PostMapping("/events/{eventId}/ticket-types/{ticketTypeId}/purchase")
    public ResponseEntity<Ticket> purchaseTicket(
            @PathVariable Long eventId,
            @PathVariable Long ticketTypeId) {

        if (!roleCheckService.AttendeeCheck()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Ticket savedTicket = ticketPurchaseService.purchaseTicket(eventId, ticketTypeId, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTicket);
    }

    @GetMapping("/my-tickets")
    public ResponseEntity<List<Ticket>> getMyTickets() {
        if (!roleCheckService.AttendeeCheck()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return ResponseEntity.ok(ticketPurchaseService.getTicketByAttendeeUsername(username));
    }
}
