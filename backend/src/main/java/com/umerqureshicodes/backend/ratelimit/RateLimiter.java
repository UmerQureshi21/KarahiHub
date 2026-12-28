package com.umerqureshicodes.backend.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// In-memory token-bucket rate limiter.
// Each (limit, key) pair gets a bucket holding up to limit.requests() tokens; a request takes one,
// and tokens refill smoothly over limit.period(). No token left -> the request is refused.
//
// In memory means: counts reset on restart and are NOT shared between replicas,
// so the app must run as a single instance for the limits to hold.
public class RateLimiter {

    // Above this many buckets, idle ones are dropped so random IPs can't grow memory forever
    private static final int CLEANUP_THRESHOLD = 10_000;

    private final Clock clock;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimiter(Clock clock) {
        this.clock = clock;
    }

    // true = allowed (a token was taken), false = over the limit
    public boolean tryAcquire(Limit limit, String key) {
        long now = clock.millis();
        if (buckets.size() > CLEANUP_THRESHOLD) {
            buckets.values().removeIf(b -> b.isIdle(now));
        }
        Bucket bucket =
                buckets.computeIfAbsent(limit.name() + ":" + key, k -> new Bucket(limit, now));
        return bucket.tryTake(now);
    }

    // One bucket. synchronized because many request threads can hit the same bucket at once.
    private static final class Bucket {
        private final int capacity;
        private final double tokensPerMilli;
        private final long periodMillis;
        private double tokens;
        private long lastRefill;

        Bucket(Limit limit, long now) {
            this.capacity = limit.requests();
            this.periodMillis = limit.period().toMillis();
            this.tokensPerMilli = (double) capacity / periodMillis;
            this.tokens = capacity;
            this.lastRefill = now;
        }

        synchronized boolean tryTake(long now) {
            tokens = Math.min(capacity, tokens + (now - lastRefill) * tokensPerMilli);
            lastRefill = now;
            if (tokens < 1) {
                return false;
            }
            tokens -= 1;
            return true;
        }

        // Unused for a full period = it would be full again anyway, so it's safe to forget
        synchronized boolean isIdle(long now) {
            return now - lastRefill >= periodMillis;
        }
    }

    // Small helper so callers can write RateLimiter.perMinute("reads", 120)
    public static Limit perMinute(String name, int requests) {
        return new Limit(name, requests, Duration.ofMinutes(1));
    }
}
