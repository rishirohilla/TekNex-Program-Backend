package com.tekion.leadmanagement.infrastructure;

import com.tekion.leadmanagement.domain.enums.NotificationType;
import com.tekion.leadmanagement.domain.valueobject.Notification;
import com.tekion.leadmanagement.domain.valueobject.NotificationResult;
import com.tekion.leadmanagement.infrastructure.adapter.EmailNotificationAdapter;
import com.tekion.leadmanagement.infrastructure.adapter.SmsNotificationAdapter;
import com.tekion.leadmanagement.infrastructure.adapter.PushNotificationAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for notification adapters.
 */
class NotificationAdaptersTest {

    private EmailNotificationAdapter emailAdapter;
    private SmsNotificationAdapter smsAdapter;
    private PushNotificationAdapter pushAdapter;

    @BeforeEach
    void setUp() {
        emailAdapter = new EmailNotificationAdapter();
        emailAdapter.clearSentNotifications();
        emailAdapter.setSimulateFailure(false);

        smsAdapter = new SmsNotificationAdapter();
        smsAdapter.clearSentNotifications();
        smsAdapter.setSimulateFailure(false);

        pushAdapter = new PushNotificationAdapter();
        pushAdapter.clearSentNotifications();
        pushAdapter.setSimulateFailure(false);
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

    // Email Adapter Tests
    @Test
    void emailAdapter_shouldSupportEmailType() {
        assertTrue(emailAdapter.supports(NotificationType.EMAIL));
        assertFalse(emailAdapter.supports(NotificationType.SMS));
        assertFalse(emailAdapter.supports(NotificationType.PUSH));
    }

    @Test
    void emailAdapter_shouldSendSuccessfully() {
        Notification notification = createNotification(NotificationType.EMAIL);
        NotificationResult result = emailAdapter.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("EmailAdapter", result.getAdapterName());
        assertEquals(1, emailAdapter.getSentNotifications().size());
    }

    @Test
    void emailAdapter_shouldSimulateFailure() {
        emailAdapter.setSimulateFailure(true);
        Notification notification = createNotification(NotificationType.EMAIL);
        NotificationResult result = emailAdapter.send(notification);

        assertFalse(result.isSuccess());
        assertTrue(result.getErrorCode().isPresent());
        assertEquals("EMAIL_SEND_FAILED", result.getErrorCode().get());
    }

    // SMS Adapter Tests
    @Test
    void smsAdapter_shouldSupportSmsType() {
        assertTrue(smsAdapter.supports(NotificationType.SMS));
        assertFalse(smsAdapter.supports(NotificationType.EMAIL));
    }

    @Test
    void smsAdapter_shouldSendSuccessfully() {
        Notification notification = createNotification(NotificationType.SMS);
        NotificationResult result = smsAdapter.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("SmsAdapter", result.getAdapterName());
    }

    @Test
    void smsAdapter_shouldSimulateFailure() {
        smsAdapter.setSimulateFailure(true);
        Notification notification = createNotification(NotificationType.SMS);
        NotificationResult result = smsAdapter.send(notification);

        assertFalse(result.isSuccess());
        assertEquals("SMS_SEND_FAILED", result.getErrorCode().get());
    }

    // Push Adapter Tests
    @Test
    void pushAdapter_shouldSupportPushType() {
        assertTrue(pushAdapter.supports(NotificationType.PUSH));
        assertFalse(pushAdapter.supports(NotificationType.EMAIL));
    }

    @Test
    void pushAdapter_shouldSendSuccessfully() {
        Notification notification = createNotification(NotificationType.PUSH);
        NotificationResult result = pushAdapter.send(notification);

        assertTrue(result.isSuccess());
        assertEquals("PushAdapter", result.getAdapterName());
    }

    // Priority Tests
    @Test
    void adapters_shouldHaveCorrectPriorities() {
        assertEquals(1, emailAdapter.getPriority());
        assertEquals(2, smsAdapter.getPriority());
        assertEquals(3, pushAdapter.getPriority());
    }

    // Name Tests
    @Test
    void adapters_shouldHaveCorrectNames() {
        assertEquals("EmailAdapter", emailAdapter.getName());
        assertEquals("SmsAdapter", smsAdapter.getName());
        assertEquals("PushAdapter", pushAdapter.getName());
    }
}

