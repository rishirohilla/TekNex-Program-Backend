package com.tekion.leadmanagement.infrastructure;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.infrastructure.adapter.InMemoryLeadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InMemoryLeadRepository.
 */
class InMemoryLeadRepositoryTest {

    private InMemoryLeadRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLeadRepository();
        repository.clear();
    }

    private Lead createLead(String dealerId, String leadId) {
        return Lead.builder()
                .leadId(leadId)
                .dealerId(dealerId)
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe")
                .build();
    }

    @Test
    void shouldSaveAndRetrieveLead() {
        Lead lead = createLead("dealer-1", "lead-1");
        repository.save(lead);

        Optional<Lead> found = repository.findByDealerIdAndLeadId("dealer-1", "lead-1");
        assertTrue(found.isPresent());
        assertEquals(lead, found.get());
    }

    @Test
    void shouldReturnEmptyForNonExistentLead() {
        Optional<Lead> found = repository.findByDealerIdAndLeadId("dealer-1", "non-existent");
        assertTrue(found.isEmpty());
    }

    @Test
    void shouldEnforceTenantIsolation() {
        Lead lead1 = createLead("dealer-1", "lead-1");
        Lead lead2 = createLead("dealer-2", "lead-1");
        
        repository.save(lead1);
        repository.save(lead2);

        // Should only find lead for correct dealer
        Optional<Lead> found = repository.findByDealerIdAndLeadId("dealer-1", "lead-1");
        assertTrue(found.isPresent());
        assertEquals("dealer-1", found.get().getDealerId());

        // Should not find lead from different dealer
        Optional<Lead> crossTenant = repository.findByDealerIdAndLeadId("dealer-2", "lead-1");
        assertTrue(crossTenant.isPresent());
        assertEquals("dealer-2", crossTenant.get().getDealerId());
    }

    @Test
    void shouldFindAllLeadsByDealer() {
        repository.save(createLead("dealer-1", "lead-1"));
        repository.save(createLead("dealer-1", "lead-2"));
        repository.save(createLead("dealer-2", "lead-3"));

        List<Lead> dealer1Leads = repository.findAllByDealerId("dealer-1");
        assertEquals(2, dealer1Leads.size());

        List<Lead> dealer2Leads = repository.findAllByDealerId("dealer-2");
        assertEquals(1, dealer2Leads.size());
    }

    @Test
    void shouldFindLeadsByState() {
        Lead newLead = createLead("dealer-1", "lead-1");
        Lead contactedLead = createLead("dealer-1", "lead-2");
        contactedLead.transitionTo(LeadState.CONTACTED);

        repository.save(newLead);
        repository.save(contactedLead);

        List<Lead> newLeads = repository.findByDealerIdAndState("dealer-1", LeadState.NEW);
        assertEquals(1, newLeads.size());

        List<Lead> contacted = repository.findByDealerIdAndState("dealer-1", LeadState.CONTACTED);
        assertEquals(1, contacted.size());
    }

    @Test
    void shouldDeleteLead() {
        Lead lead = createLead("dealer-1", "lead-1");
        repository.save(lead);

        boolean deleted = repository.delete("dealer-1", "lead-1");
        assertTrue(deleted);
        assertTrue(repository.findByDealerIdAndLeadId("dealer-1", "lead-1").isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistent() {
        boolean deleted = repository.delete("dealer-1", "non-existent");
        assertFalse(deleted);
    }

    @Test
    void shouldCheckIfLeadExists() {
        Lead lead = createLead("dealer-1", "lead-1");
        repository.save(lead);

        assertTrue(repository.exists("dealer-1", "lead-1"));
        assertFalse(repository.exists("dealer-1", "non-existent"));
        assertFalse(repository.exists("dealer-2", "lead-1"));
    }

    @Test
    void shouldCountLeadsByDealer() {
        repository.save(createLead("dealer-1", "lead-1"));
        repository.save(createLead("dealer-1", "lead-2"));
        repository.save(createLead("dealer-2", "lead-3"));

        assertEquals(2, repository.countByDealerId("dealer-1"));
        assertEquals(1, repository.countByDealerId("dealer-2"));
        assertEquals(0, repository.countByDealerId("dealer-3"));
    }

    @Test
    void shouldReturnEmptyListForNullDealer() {
        List<Lead> leads = repository.findAllByDealerId(null);
        assertTrue(leads.isEmpty());
    }

    @Test
    void shouldReturnEmptyOptionalForNullParameters() {
        assertTrue(repository.findByDealerIdAndLeadId(null, "lead-1").isEmpty());
        assertTrue(repository.findByDealerIdAndLeadId("dealer-1", null).isEmpty());
    }
}

