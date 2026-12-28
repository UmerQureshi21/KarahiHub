package com.umerqureshicodes.backend.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import com.umerqureshicodes.backend.auth.AppUser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Clock;

class RateLimitFilterTests {

    @AfterEach
    void clearUser() {
        SecurityContextHolder.clearContext();
    }

    // Sends `times` identical requests through the filter, returns the last status
    private static int send(RateLimitFilter filter, int times, MockHttpServletRequest request)
            throws Exception {
        int status = 0;
        for (int i = 0; i < times; i++) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(request, response, new MockFilterChain());
            status = response.getStatus();
        }
        return status;
    }

    private static MockHttpServletRequest login(String ip) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.setRemoteAddr(ip);
        return request;
    }

    @Test
    void login_over_limit_returns_429() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(new RateLimiter(Clock.systemUTC()), "");
        int limit = RateLimitFilter.LOGIN_PER_IP.requests();

        assertThat(send(filter, limit, login("10.0.0.1"))).isEqualTo(200);
        assertThat(send(filter, 1, login("10.0.0.1"))).isEqualTo(429);
        assertThat(send(filter, 1, login("10.0.0.2"))).isEqualTo(200);
    }

    @Test
    void spoofed_ip_header_is_ignored_when_not_configured() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(new RateLimiter(Clock.systemUTC()), "");
        send(filter, RateLimitFilter.LOGIN_PER_IP.requests(), login("10.0.0.1"));

        MockHttpServletRequest spoofed = login("10.0.0.1");
        spoofed.addHeader("X-Real-IP", "9.9.9.9");
        spoofed.addHeader("X-Forwarded-For", "9.9.9.9");

        assertThat(send(filter, 1, spoofed)).isEqualTo(429);
    }

    @Test
    void configured_proxy_header_is_used_as_client_ip() throws Exception {
        RateLimitFilter filter =
                new RateLimitFilter(new RateLimiter(Clock.systemUTC()), "X-Real-IP");
        MockHttpServletRequest first = login("172.16.0.1"); // the proxy's own address
        first.addHeader("X-Real-IP", "1.1.1.1");
        send(filter, RateLimitFilter.LOGIN_PER_IP.requests() + 1, first);

        MockHttpServletRequest otherClient = login("172.16.0.1");
        otherClient.addHeader("X-Real-IP", "2.2.2.2");

        assertThat(send(filter, 1, otherClient)).isEqualTo(200);
    }

    @Test
    void recipe_creates_are_capped_per_user_per_day() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(new RateLimiter(Clock.systemUTC()), "");
        AppUser user = new AppUser();
        user.setEmail("cook@example.com");
        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(user, null, null));
        MockHttpServletRequest create = new MockHttpServletRequest("POST", "/api/recipes");

        int cap = RateLimitFilter.RECIPE_CREATES_PER_USER.requests();
        assertThat(send(filter, cap, create)).isEqualTo(200);
        assertThat(send(filter, 1, create)).isEqualTo(429);
    }
}
