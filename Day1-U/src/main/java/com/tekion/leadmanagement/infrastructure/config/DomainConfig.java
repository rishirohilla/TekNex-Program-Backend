package com.tekion.leadmanagement.infrastructure.config;

import com.tekion.leadmanagement.domain.port.NotificationPort;
import com.tekion.leadmanagement.domain.service.*;
import com.tekion.leadmanagement.domain.service.rules.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Spring configuration for domain services.
 * Wires domain services with their dependencies.
 */
@Configuration
public class DomainConfig {

    @Bean
    public List<ScoringRule> scoringRules() {
        return List.of(
                new SourceQualityRule(),
                new VehicleAgeRule(),
                new TradeInValueRule(),
                new EngagementRule(),
                new RecencyRule()
        );
    }

    @Bean
    public LeadScoringEngine leadScoringEngine(List<ScoringRule> scoringRules) {
        return new LeadScoringEngine(scoringRules);
    }

    @Bean
    public RateLimiter rateLimiter() {
        return new RateLimiter(5); // Max 5 notifications per lead per day
    }

    @Bean
    public NotificationRouter notificationRouter(
            List<NotificationPort> adapters,
            RateLimiter rateLimiter) {
        return new NotificationRouter(adapters, rateLimiter);
    }
}

