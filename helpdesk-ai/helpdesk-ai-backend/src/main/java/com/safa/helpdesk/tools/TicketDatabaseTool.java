package com.safa.helpdesk.tools;

import com.safa.helpdesk.entity.Ticket;
import com.safa.helpdesk.services.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TicketDatabaseTool {

    private final TicketService ticketService;

    // Create Ticket Tool
    @Tool(description = "This tool helps to create new ticket in database.")
    public Ticket createTicketTool(@ToolParam(description = "Ticket fields required to create new ticket.") Ticket ticket){

        return ticketService.createTicket(ticket);
    }

    // get Ticket by username Tool
    @Tool(description = "This tool helps to get ticket by email.")
    public Ticket getTicketByEmailTool(@ToolParam(description = "email whose ticker is required.") String email){

        return ticketService.getTicketByEmail(email);
    }

    // update Ticket by ticketId Tool
    @Tool(description = "This tool helps to update ticket")
    public Ticket updateTicketTool(@ToolParam(description = "new ticket details with ticket id.") Ticket ticket){

        return ticketService.updateTicket(ticket);
    }

    // Get current System Time
    @Tool(description = "This tool helps to get the current system time.")
    public String getCurrentTime(){

        return String.valueOf(System.currentTimeMillis());
    }

}
