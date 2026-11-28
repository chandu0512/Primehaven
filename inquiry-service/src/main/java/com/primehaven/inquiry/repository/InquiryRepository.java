package com.primehaven.inquiry.repository;

import com.primehaven.inquiry.model.Inquiry;
import com.primehaven.inquiry.model.InquiryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    List<Inquiry> findByPropertyId(Long propertyId);

    List<Inquiry> findByClientId(Long clientId);

    List<Inquiry> findByAgentId(Long agentId);

    @Query("SELECT i FROM Inquiry i WHERE " +
           "(:propertyId IS NULL OR i.propertyId = :propertyId) AND " +
           "(:clientId IS NULL OR i.clientId = :clientId) AND " +
           "(:agentId IS NULL OR i.agentId = :agentId) AND " +
           "(:status IS NULL OR i.status = :status) " +
           "ORDER BY i.createdAt DESC")
    List<Inquiry> searchInquiries(
            @Param("propertyId") Long propertyId,
            @Param("clientId") Long clientId,
            @Param("agentId") Long agentId,
            @Param("status") InquiryStatus status
    );
}
