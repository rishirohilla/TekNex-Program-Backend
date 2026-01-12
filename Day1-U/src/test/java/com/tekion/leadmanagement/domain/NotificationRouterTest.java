package com.tekion.leadmanagement.domain;

import com.tekion.leadmanagement.domain.entity.Lead;
import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.service.NotificationRouter;
import com.tekion.leadmanagement.domain.service.RateLimiter;
import com.tekion.leadmanagement.domain.valueobject.Notification;
import com.tekion.leadmanagement.domain.valueobject.NotificationResult;
import com.tekion.leadmanagement.infrastructure.adapter.EmailNotificationAdapter;
import com.tekion.leadmanagement.infrastructure.adapter.SmsNotificationAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for NotificationRouter.
 */
class NotificationRouterTest {

    private NotificationRouter router;
    private EmailNotificationAdapter emailAdapter;
    private SmsNotificationAdapter smsAdapter;
    private RateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        emailAdapter = new EmailNotificationAdapter();
        emailAdapter.clearSentNotifications();
        emailAdapter.setSimulateFailure(false);

        smsAdapter = new SmsNotificationAdapter();
        smsAdapter.clearSentNotifications();
        smsAdapter.setSimulateFailure(false);

        rateLimiter = new RateLimiter(3);
        rateLimiter.clear();

        router = new NotificationRouter(List.of(emailAdapter, smsAdapter), rateLimiter);
    }

    private Lead createLead() {
        return Lead.builder()
                .leadId("lead-1")
                .dealerId("dealer-1")
                .tenantId("tenant-1")
                .firstName("John")
                .lastName("Doe")
                .preferredChannel(NotificationType.EMAIL)
                .build();
    }

    private Notification createNotification(NotificationType type) {
        return Notification.builder()
                .type(type)
                .recipient("test@example.com")
                .message("Test message")
                .subject("Test subject")
                .leadId("lead-1")
                .dealerId("dealer-1")
                .build();
    }

    @Test
    void shouldRouteToPreferredChannel() {
        Lead lead = createLead();
        Notification notification = createNotification(NotificationType.EMAIL);

        NotificationResult result = router.route(notification, lead);

        assertTrue(result.isSuccess());
        assertEquals("EmailAdapter", result.getAdapterName());
        assertEquals(1, emailAdapter.getSentNotifications().size());
    }

    @Test
    void shouldFailoverWhenPreferredChannelFails() {
        emailAdapter.setSimulateFailure(true);
        Lead lead = createLead();
        Notification notification = createNotification(NotificationType.EMAIL);

        NotificationResult result = router.route(notification, lead);

        assertTrue(result.isSuccess());
        assertEquals("SmsAdapter", result.getAdapterName());
    }

    @Test
    void shouldEnforceRateLimiting() {
        Lead lead = createLead();
        Notification notification = createNotification(NotificationType.EMAIL);

        // Send 3 notifications (within limit)
        for (int i = 0; i < 3; i++) {
            NotificationResult result = router.route(notification, lead);
            assertTrue(result.isSuccess());
        }

        // 4th should be rate limited
        NotificationResult result = router.route(notification, lead);
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorCode().isPresent());
        assertEquals("RATE_LIMITED", result.getErrorCode().get());
    }

    @Test
    void shouldThrowOnNullNotification() {
        Lead lead = createLead();
        assertThrows(NullPointerException.class, () -> router.route(null, lead));
    }

    @Test
    void shouldThrowOnNullLead() {
        Notification notification = createNotification(NotificationType.EMAIL);
        assertThrows(NullPointerException.class, () -> router.route(notification, null));
    }

    @Test
    void shouldReturnAllAdapters() {
        assertEquals(2, router.getAdapters().size());
    }

    @Test
    void shouldFailWhenAllChannelsFail() {
        emailAdapter.setSimulateFailure(true);
        smsAdapter.setSimulateFailure(true);

        Lead lead = createLead();
        Notification notification = createNotification(NotificationType.EMAIL);

        NotificationResult result = router.route(notification, lead);

        assertFalse(result.isSuccess());
        assertEquals("ALL_CHANNELS_FAILED", result.getErrorCode().orElse(""));
    }
}

