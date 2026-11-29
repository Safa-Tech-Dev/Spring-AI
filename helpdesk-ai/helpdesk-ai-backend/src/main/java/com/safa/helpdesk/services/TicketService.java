package com.safa.helpdesk.services;

import com.safa.helpdesk.entity.Ticket;
import com.safa.helpdesk.repository.TicketRepository;
import io.swagger.v3.oas.annotations.servers.Server;
import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
@Getter
@Setter
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;


    // Create Ticket
    @Transactional
    public Ticket createTicket(Ticket tickets){

        tickets.setId(null);
        return ticketRepository.save(tickets);
    }

    // update Ticket
    @Transactional
    public Ticket updateTicket(Ticket tickets){

        return ticketRepository.save(tickets);
    }
    // get Ticket
    public Ticket getTicket(Long ticketId){
        return ticketRepository.findById(ticketId).orElse(null);
    }

    // get Ticket By Username
    public Ticket getTicketByEmail(String email){

        return ticketRepository.findByEmail(email).orElse(null);
    }
}
