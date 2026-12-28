package com.umerqureshicodes.backend.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// GET /health -> 200 {"status":"ok"}. Railway calls this to decide whether a deploy is live.
// Public (see SecurityConfig) and touches nothing else, so it's cheap and leaks nothing.
@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
