package com.tekion.leadmanagement.infrastructure.adapter;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.LeadState;
import com.tekion.leadmanagement.domain.port.LeadPersistencePort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of LeadPersistencePort.
 * Uses composite key (dealerId, leadId) for tenant isolation.
 */
@Repository
public class InMemoryLeadRepository implements LeadPersistencePort {

    // Key: "dealerId:leadId"
    private final Map<String, Lead> storage = new ConcurrentHashMap<>();

    private String createKey(String dealerId, String leadId) {
        return dealerId + ":" + leadId;
    }

    @Override
    public Lead save(Lead lead) {
        String key = createKey(lead.getDealerId(), lead.getLeadId());
        storage.put(key, lead);
        return lead;
    }

    @Override
    public Optional<Lead> findByDealerIdAndLeadId(String dealerId, String leadId) {
        if (dealerId == null || leadId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(createKey(dealerId, leadId)));
    }

    @Override
    public List<Lead> findAllByDealerId(String dealerId) {
        if (dealerId == null) {
            return List.of();
        }
        return storage.values().stream()
                .filter(lead -> dealerId.equals(lead.getDealerId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Lead> findByDealerIdAndState(String dealerId, LeadState state) {
        if (dealerId == null || state == null) {
            return List.of();
        }
        return storage.values().stream()
                .filter(lead -> dealerId.equals(lead.getDealerId()))
                .filter(lead -> state.equals(lead.getState()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean delete(String dealerId, String leadId) {
        if (dealerId == null || leadId == null) {
            return false;
        }
        return storage.remove(createKey(dealerId, leadId)) != null;
    }

    @Override
    public boolean exists(String dealerId, String leadId) {
        if (dealerId == null || leadId == null) {
            return false;
        }
        return storage.containsKey(createKey(dealerId, leadId));
    }

    @Override
    public long countByDealerId(String dealerId) {
        if (dealerId == null) {
            return 0;
        }
        return storage.values().stream()
                .filter(lead -> dealerId.equals(lead.getDealerId()))
                .count();
    }

    /**
     * Clears all data - useful for testing.
     */
    public void clear() {
        storage.clear();
    }
}

