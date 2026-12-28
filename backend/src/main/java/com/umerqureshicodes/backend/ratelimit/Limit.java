package com.umerqureshicodes.backend.ratelimit;

import java.time.Duration;

// "At most `requests` requests per `period`", e.g. new Limit("login", 10, Duration.ofMinutes(1)).
// name keeps buckets for different rules apart when they share a key (same IP or user).
public record Limit(String name, int requests, Duration period) {

    public Limit {
        if (requests <= 0) {
            throw new IllegalArgumentException("requests must be positive: " + requests);
        }
        if (period.isZero() || period.isNegative()) {
            throw new IllegalArgumentException("period must be positive: " + period);
        }
    }
}
