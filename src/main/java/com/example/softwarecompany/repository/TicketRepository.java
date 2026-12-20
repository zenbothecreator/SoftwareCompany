package com.example.softwarecompany.repository;

import com.example.softwarecompany.model.Ticket;
import com.example.softwarecompany.model.TicketStatus;

import java.util.List;

public interface TicketRepository extends CrudRepository<Ticket, Long> {
    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByClientId(Long clientId);

    List<Ticket> findByProjectId(Long projectId);

    long countByStatus(TicketStatus status);
}
