package com.safa.helpdesk.repository;

import com.safa.helpdesk.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

//    Optional<Tickets> findByTicketId(Long ticketId);
    Optional<Ticket> findByEmail(String email);
}
