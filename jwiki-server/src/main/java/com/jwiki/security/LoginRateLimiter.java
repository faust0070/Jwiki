package com.jwiki.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_SECONDS = 300;

    private final ConcurrentHashMap<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        AttemptInfo info = attempts.get(key);
        if (info == null) return false;
        if (info.count >= MAX_ATTEMPTS) {
            if (Instant.now().getEpochSecond() - info.lastAttempt < LOCKOUT_DURATION_SECONDS) {
                return true;
            }
            attempts.remove(key);
        }
        return false;
    }

    public void recordFailure(String key) {
        attempts.compute(key, (k, v) -> {
            if (v == null || Instant.now().getEpochSecond() - v.lastAttempt > LOCKOUT_DURATION_SECONDS) {
                return new AttemptInfo(1, Instant.now().getEpochSecond());
            }
            return new AttemptInfo(v.count + 1, Instant.now().getEpochSecond());
        });
    }

    public void recordSuccess(String key) {
        attempts.remove(key);
    }

    public long getRemainingLockoutSeconds(String key) {
        AttemptInfo info = attempts.get(key);
        if (info == null || info.count < MAX_ATTEMPTS) return 0;
        long remaining = LOCKOUT_DURATION_SECONDS - (Instant.now().getEpochSecond() - info.lastAttempt);
        return Math.max(0, remaining);
    }

    private static class AttemptInfo {
        int count;
        long lastAttempt;
        AttemptInfo(int count, long lastAttempt) {
            this.count = count;
            this.lastAttempt = lastAttempt;
        }
    }
}
