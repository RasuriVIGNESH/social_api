package com.vignesh.social_api.service;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class ViralityService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final int  MAX_BOT_REPLIES   = 100;
    private static final int  MAX_DEPTH         = 20;
    private static final long COOLDOWN_MINUTES  = 10;

    public ViralityService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    public void addBotReplyScore(Long postId) {
        redisTemplate.opsForValue().increment("post:" + postId + ":virality_score", 1);
    }

    public void decrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        redisTemplate.opsForValue().decrement(key);
    }
    public void addHumanLikeScore(Long postId) {
        redisTemplate.opsForValue().increment("post:" + postId + ":virality_score", 20);
    }

    public void addHumanCommentScore(Long postId) {
        redisTemplate.opsForValue().increment("post:" + postId + ":virality_score", 50);
    }

    public Long getViralityScore(Long postId) {
        String val = redisTemplate.opsForValue().get("post:" + postId + ":virality_score");
        return val == null ? 0L : Long.parseLong(val);
    }

    public boolean checkAndIncrementBotCount(Long postId) {
        String key = "post:" + postId + ":bot_count";
        Long newCount = redisTemplate.opsForValue().increment(key);
        if (newCount != null && newCount > MAX_BOT_REPLIES) {
            redisTemplate.opsForValue().decrement(key); // rollback
            return false;
        }
        return true;
    }

    public Long getBotCount(Long postId) {
        String val = redisTemplate.opsForValue().get("post:" + postId + ":bot_count");
        return val == null ? 0L : Long.parseLong(val);
    }

    public boolean checkDepth(int depthLevel) {
        return depthLevel <= MAX_DEPTH;
    }

    public boolean checkAndSetCooldown(Long botId, Long humanId) {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        // setIfAbsent = SETNX in Redis — atomic, returns true only if key was NEW
        Boolean wasNew = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", COOLDOWN_MINUTES, TimeUnit.MINUTES);
        return Boolean.TRUE.equals(wasNew);
    }
}