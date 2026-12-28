package com.umerqureshicodes.backend.ratelimit;

import com.umerqureshicodes.backend.auth.AppUser;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

// Applies rate limits to EVERY request. Runs after JwtAuthenticationFilter so the user is known.
// Not a @Component on purpose: Spring Boot would also register it as a plain servlet filter,
// running it twice. SecurityConfig creates it and puts it in the security chain.
public class RateLimitFilter extends OncePerRequestFilter {

    // Per client IP — applies to everyone, logged in or not
    static final Limit ANY_REQUEST_PER_IP = RateLimiter.perMinute("ip", 300);
    static final Limit LOGIN_PER_IP = RateLimiter.perMinute("login", 10);
    static final Limit REGISTER_PER_IP = new Limit("register", 5, Duration.ofHours(1));
    static final Limit REFRESH_PER_IP = RateLimiter.perMinute("refresh", 30);
    // Per logged-in user
    static final Limit READS_PER_USER = RateLimiter.perMinute("reads", 200);
    static final Limit WRITES_PER_USER = RateLimiter.perMinute("writes", 60);
    static final Limit RECIPE_CREATES_PER_USER = new Limit("recipe-create", 20, Duration.ofDays(1));

    private final RateLimiter rateLimiter;
    // Header the hosting proxy puts the real client IP in (Railway: X-Real-IP).
    // Blank = use the socket address (local dev). Never a raw client-controlled X-Forwarded-For.
    private final String clientIpHeader;

    public RateLimitFilter(RateLimiter rateLimiter, String clientIpHeader) {
        this.rateLimiter = rateLimiter;
        this.clientIpHeader = clientIpHeader;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        for (LimitAndKey rule : rulesFor(request)) {
            if (!rateLimiter.tryAcquire(rule.limit(), rule.key())) {
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter()
                        .write("{\"status\":429,\"message\":\"Too many requests, slow down\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private record LimitAndKey(Limit limit, String key) {}

    // Which limits this request counts against
    private List<LimitAndKey> rulesFor(HttpServletRequest request) {
        String ip = clientIp(request);
        String path = request.getRequestURI();
        boolean isPost = "POST".equals(request.getMethod());
        List<LimitAndKey> rules = new ArrayList<>();
        rules.add(new LimitAndKey(ANY_REQUEST_PER_IP, ip));

        if (isPost && path.equals("/api/auth/login")) rules.add(new LimitAndKey(LOGIN_PER_IP, ip));
        if (isPost && path.equals("/api/auth/register"))
            rules.add(new LimitAndKey(REGISTER_PER_IP, ip));
        if (isPost && path.equals("/api/auth/refresh"))
            rules.add(new LimitAndKey(REFRESH_PER_IP, ip));

        String email = currentUserEmail();
        if (email != null) {
            boolean isRead =
                    "GET".equals(request.getMethod()) || path.equals("/api/recipes/search");
            rules.add(new LimitAndKey(isRead ? READS_PER_USER : WRITES_PER_USER, email));
            if (isPost && path.equals("/api/recipes")) {
                rules.add(new LimitAndKey(RECIPE_CREATES_PER_USER, email));
            }
        }
        return rules;
    }

    private String clientIp(HttpServletRequest request) {
        if (!clientIpHeader.isBlank()) {
            String fromProxy = request.getHeader(clientIpHeader);
            if (fromProxy != null && !fromProxy.isBlank()) return fromProxy.trim();
        }
        return request.getRemoteAddr();
    }

    // Email of the user JwtAuthenticationFilter put in the SecurityContext, or null if anonymous
    private static String currentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AppUser user) return user.getEmail();
        return null;
    }
}
