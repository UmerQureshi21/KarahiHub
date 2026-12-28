package com.umerqureshicodes.backend.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

class RateLimiterTests {

    // A clock the test can move forward by hand
    private static final class FakeClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }

    private static final Limit THREE_PER_MINUTE = new Limit("test", 3, Duration.ofMinutes(1));

    @Test
    void requests_over_the_limit_are_refused() {
        RateLimiter limiter = new RateLimiter(new FakeClock());

        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "1.2.3.4")).isTrue();
        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "1.2.3.4")).isTrue();
        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "1.2.3.4")).isTrue();
        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "1.2.3.4")).isFalse();
    }

    @Test
    void tokens_refill_over_time() {
        FakeClock clock = new FakeClock();
        RateLimiter limiter = new RateLimiter(clock);
        for (int i = 0; i < 3; i++) limiter.tryAcquire(THREE_PER_MINUTE, "k");

        clock.advance(Duration.ofSeconds(20)); // 1/3 of the period = 1 token back

        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "k")).isTrue();
        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "k")).isFalse();
    }

    @Test
    void different_keys_have_separate_buckets() {
        RateLimiter limiter = new RateLimiter(new FakeClock());
        for (int i = 0; i < 3; i++) limiter.tryAcquire(THREE_PER_MINUTE, "alice");

        assertThat(limiter.tryAcquire(THREE_PER_MINUTE, "bob")).isTrue();
    }

    @Test
    void different_limits_on_same_key_are_separate() {
        RateLimiter limiter = new RateLimiter(new FakeClock());
        for (int i = 0; i < 3; i++) limiter.tryAcquire(THREE_PER_MINUTE, "alice");

        Limit other = new Limit("other", 1, Duration.ofMinutes(1));
        assertThat(limiter.tryAcquire(other, "alice")).isTrue();
    }

    @Test
    void non_positive_limit_raises() {
        assertThatThrownBy(() -> new Limit("bad", 0, Duration.ofMinutes(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
