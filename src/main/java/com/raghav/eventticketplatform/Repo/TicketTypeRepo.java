package com.raghav.eventticketplatform.Repo;

import com.raghav.eventticketplatform.Entity.TicketType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketTypeRepo extends JpaRepository<TicketType,Long> {
    TicketType findTicketTypeByTicketTypeId(Long ticketTypeId);

    // Locks this ticket-type row until the surrounding transaction completes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ticketType from TicketType ticketType where ticketType.ticketTypeId = :ticketTypeId")
    Optional<TicketType> findByTicketTypeIdForUpdate(@Param("ticketTypeId") Long ticketTypeId);
}
