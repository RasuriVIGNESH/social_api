package com.vignesh.social_api.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class NotificationService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final long NOTIF_COOLDOWN_MINUTES = 15;

    public NotificationService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void handleBotInteraction(Long userId, String botName, Long postId) {
        String cooldownKey = "notif:cooldown:user_" + userId;
        String pendingKey  = "user:" + userId + ":pending_notifs";
        String message     = botName + " replied to your post #" + postId;

        Boolean hasCooldown = redisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(hasCooldown)) {
            redisTemplate.opsForList().rightPush(pendingKey, message);
        } else {
            System.out.println("[NOTIF] Push Notification Sent to User " + userId
                    + ": " + message);
            redisTemplate.opsForValue().set(cooldownKey, "1",
                    NOTIF_COOLDOWN_MINUTES, TimeUnit.MINUTES);
        }
    }
    public void flushPendingNotifications(Long userId) {
        String pendingKey = "user:" + userId + ":pending_notifs";
        Long size = redisTemplate.opsForList().size(pendingKey);
        if (size == null || size == 0) return;

        List<String> messages = redisTemplate.opsForList().range(pendingKey, 0, -1);
        redisTemplate.delete(pendingKey);

        if (messages != null && !messages.isEmpty()) {
            String first = messages.get(0);
            int others = messages.size() - 1;
            System.out.println("[NOTIF] Summarized Push Notification to User " + userId
                    + ": " + first
                    + (others > 0 ? " and " + others + " others interacted with your posts." : ""));
        }
    }
}
