package com.primehaven.visit.repository;

import com.primehaven.visit.model.Visit;
import com.primehaven.visit.model.VisitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findByPropertyId(Long propertyId);

    List<Visit> findByClientId(Long clientId);

    List<Visit> findByAgentId(Long agentId);

    List<Visit> findByPropertyIdAndScheduledDate(Long propertyId, LocalDate scheduledDate);

    @Query("SELECT v FROM Visit v WHERE " +
           "(:propertyId IS NULL OR v.propertyId = :propertyId) AND " +
           "(:clientId IS NULL OR v.clientId = :clientId) AND " +
           "(:agentId IS NULL OR v.agentId = :agentId) AND " +
           "(:status IS NULL OR v.status = :status) " +
           "ORDER BY v.scheduledDate DESC")
    List<Visit> searchVisits(
            @Param("propertyId") Long propertyId,
            @Param("clientId") Long clientId,
            @Param("agentId") Long agentId,
            @Param("status") VisitStatus status
    );
}
