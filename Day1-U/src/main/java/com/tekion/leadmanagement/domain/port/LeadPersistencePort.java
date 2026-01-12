package com.tekion.leadmanagement.domain.port;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadState;

import java.util.List;
import java.util.Optional;

/**
 * Output port for Lead persistence operations.
 * All methods are tenant-aware (require dealerId).
 * Returns Optional or List - never null.
 */
public interface LeadPersistencePort {

    /**
     * Saves a lead. Creates if new, updates if exists.
     * @param lead the lead to save
     * @return the saved lead
     */
    Lead save(Lead lead);

    /**
     * Finds a lead by its ID within a specific dealer.
     * @param dealerId the dealer/tenant identifier
     * @param leadId the lead identifier
     * @return Optional containing the lead if found
     */
    Optional<Lead> findByDealerIdAndLeadId(String dealerId, String leadId);

    /**
     * Finds all leads for a specific dealer.
     * @param dealerId the dealer/tenant identifier
     * @return list of leads (empty list if none found)
     */
    List<Lead> findAllByDealerId(String dealerId);

    /**
     * Finds leads by dealer and state.
     * @param dealerId the dealer/tenant identifier
     * @param state the lead state to filter by
     * @return list of matching leads
     */
    List<Lead> findByDealerIdAndState(String dealerId, LeadState state);

    /**
     * Deletes a lead.
     * @param dealerId the dealer/tenant identifier
     * @param leadId the lead identifier
     * @return true if deleted, false if not found
     */
    boolean delete(String dealerId, String leadId);

    /**
     * Checks if a lead exists.
     * @param dealerId the dealer/tenant identifier
     * @param leadId the lead identifier
     * @return true if exists
     */
    boolean exists(String dealerId, String leadId);

    /**
     * Counts leads for a dealer.
     * @param dealerId the dealer/tenant identifier
     * @return count of leads
     */
    long countByDealerId(String dealerId);
}

