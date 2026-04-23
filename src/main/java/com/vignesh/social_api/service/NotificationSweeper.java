package com.vignesh.social_api.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class NotificationSweeper {
    private final RedisTemplate<String,String> redisTemplate;
    private final NotificationService notificationService;

    public NotificationSweeper(RedisTemplate<String, String> redisTemplate, NotificationService notificationService) {
        this.redisTemplate = redisTemplate;
        this.notificationService = notificationService;
    }
    @Scheduled(fixedRate = 300000)
    public void sweepPendingNotifications() {
        System.out.println("[CRON] Sweeper running at: " + java.time.LocalTime.now());
        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");
        if (keys == null || keys.isEmpty()) return;

        for (String key : keys) {
            String[] parts = key.split(":");
            if (parts.length < 3) continue;
            try {
                Long userId = Long.parseLong(parts[1]);
                notificationService.flushPendingNotifications(userId);
            } catch (NumberFormatException e) {
                System.err.println("[CRON] Invalid key: " + key);
            }
        }
    }

}
