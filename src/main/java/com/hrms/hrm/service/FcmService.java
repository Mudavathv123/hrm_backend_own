package com.hrms.hrm.service;


import com.google.firebase.messaging.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Slf4j
public class FcmService {

    @Value("${app.frontend-url:https://d26mxacz2d6zh9.cloudfront.net}")
    private String frontendUrl;

    /**
     * Send a push notification to a single device token.
     * Returns true if sent successfully, false otherwise.
     */
    public boolean sendPushNotification(String token, String title, String body, String clickAction) {
        try {
            if (token == null || token.isBlank()) {
                log.warn("FCM token is null or blank, skipping push notification");
                return false;
            }

            Message msg = Message.builder()
                    .setToken(token)

                    // Data payload (works in background + foreground)
                    .putData("title", title)
                    .putData("body", body)
                    .putData("clickAction", normalizeClickAction(clickAction))

                    // Notification payload (auto-displays on mobile)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())

                    // Web push config with icon and click action
                    .setWebpushConfig(WebpushConfig.builder()
                            .setNotification(WebpushNotification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .setIcon(normalizeAssetUrl("/logo192.png"))
                                    .build())
                            .setFcmOptions(WebpushFcmOptions.builder()
                                    .setLink(normalizeClickAction(clickAction))
                                    .build())
                            .build())

                    // Android config with high priority
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .setNotification(AndroidNotification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .setIcon("ic_notification")
                                    .setChannelId("hrms_notifications")
                                    .build())
                            .build())

                    .build();

            String response = FirebaseMessaging.getInstance().send(msg);
            log.info("FCM Notification sent successfully: {}", response);
            return true;

        } catch (FirebaseMessagingException e) {
            // Handle specific error codes
            if (e.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED
                    || e.getMessagingErrorCode() == MessagingErrorCode.INVALID_ARGUMENT) {
                log.warn("FCM token is invalid or unregistered: {}. Token: {}", e.getMessage(), maskToken(token));
            } else {
                log.error("FCM notification failed: {} (code: {})", e.getMessage(), e.getMessagingErrorCode(), e);
            }
            return false;
        } catch (Exception e) {
            log.error("FCM notification failed unexpectedly: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Send push notifications to multiple device tokens at once.
     * Uses Firebase batch send for efficiency.
     */
    public void sendPushNotificationToMultiple(List<String> tokens, String title, String body, String clickAction) {
        if (tokens == null || tokens.isEmpty()) {
            return;
        }

        // Filter out null/blank tokens
        List<String> validTokens = tokens.stream()
                .filter(t -> t != null && !t.isBlank())
                .collect(Collectors.toList());

        if (validTokens.isEmpty()) {
            return;
        }

        try {
            MulticastMessage message = MulticastMessage.builder()
                    .addAllTokens(validTokens)
                    .putData("title", title)
                    .putData("body", body)
                    .putData("clickAction", normalizeClickAction(clickAction))
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .setWebpushConfig(WebpushConfig.builder()
                            .setNotification(WebpushNotification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .setIcon(normalizeAssetUrl("/logo192.png"))
                                    .build())
                            .setFcmOptions(WebpushFcmOptions.builder()
                                    .setLink(normalizeClickAction(clickAction))
                                    .build())
                            .build())
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .setNotification(AndroidNotification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .setIcon("ic_notification")
                                    .setChannelId("hrms_notifications")
                                    .build())
                            .build())
                    .build();

            BatchResponse response = FirebaseMessaging.getInstance().sendEachForMulticast(message);
            log.info("FCM batch send: {} success, {} failures out of {} tokens",
                    response.getSuccessCount(), response.getFailureCount(), validTokens.size());

            // Log individual failures for debugging
            if (response.getFailureCount() > 0) {
                List<SendResponse> responses = response.getResponses();
                for (int i = 0; i < responses.size(); i++) {
                    if (!responses.get(i).isSuccessful()) {
                        log.warn("FCM batch send failed for token index {}: {}",
                                i, responses.get(i).getException().getMessage());
                    }
                }
            }

        } catch (Exception e) {
            log.error("FCM batch send failed: {}", e.getMessage(), e);
        }
    }

    /**
     * Mask token for safe logging (show first 10 chars only).
     */
    private String maskToken(String token) {
        if (token == null || token.length() <= 10) return "***";
        return token.substring(0, 10) + "...";
    }

    private String normalizeClickAction(String clickAction) {
        String action = clickAction == null || clickAction.isBlank() ? "/" : clickAction;
        if (action.startsWith("http://") || action.startsWith("https://")) {
            return action;
        }

        String base = frontendUrl.endsWith("/")
                ? frontendUrl.substring(0, frontendUrl.length() - 1)
                : frontendUrl;
        String path = action.startsWith("/") ? action : "/" + action;
        return base + path;
    }

    private String normalizeAssetUrl(String path) {
        return normalizeClickAction(path);
    }
}
