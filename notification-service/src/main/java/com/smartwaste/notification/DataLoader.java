package com.smartwaste.notification;

import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner seedNotifications(NotificationRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.save(notification(1L, "Pickup scheduled", "Your recyclable waste pickup is scheduled for tomorrow morning."));
            repository.save(notification(1L, "Route assigned", "Collector Amit has been assigned to your Green Park request."));
            repository.save(notification(2L, "New route", "You have 3 pickups assigned on the Green Park Morning Route."));
        };
    }

    private Notification notification(Long userId, String title, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReadFlag(false);
        notification.setCreatedAt(LocalDateTime.now());
        return notification;
    }
}
