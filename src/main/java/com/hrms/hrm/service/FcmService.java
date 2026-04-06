package com.hrms.hrm.service;


import com.google.firebase.messaging.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class FcmService {

    public void sendPushNotification(String token, String title, String message, String clickAction) {
        try {

            Message msg = Message.builder()
                    .setToken(token)


                    .putData("title", title)
                    .putData("body", message)
                    .putData("clickAction", clickAction != null ? clickAction : "/")


                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(message)
                            .build())

                    .build();

            String response = FirebaseMessaging.getInstance().send(msg);

            log.info("FCM Notification sent successfully: {}", response);

        } catch (Exception e) {
            log.error("FCM notification failed: {}", e.getMessage(), e);
        }
    }
}