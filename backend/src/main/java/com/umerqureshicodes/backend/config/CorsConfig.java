package com.umerqureshicodes.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 *   A @Configuration class — Spring picks it up at startup and says "this class defines beans (objects) that I need to manage." It scans
 *   for any @Bean methods inside it and runs them, putting the returned objects into Spring's application context (basically a big
 *   container of managed objects).
 */

@Configuration
public class CorsConfig {

    // The one browser origin allowed to call the API, e.g. https://karahi-hub.vercel.app
    // Set FRONTEND_URL on the host; defaults to the Vite dev server locally.
    private final String frontendUrl;

    public CorsConfig(@Value("${app.frontend-url}") String frontendUrl) {
        this.frontendUrl = frontendUrl;
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // allowCredentials(true) is required for the browser to send the refresh_token cookie.
                // CORS spec forbids allowedOrigins("*") when credentials are enabled,
                // so we specify the frontend origin explicitly.
                registry.addMapping("/**")
                        .allowedOrigins(frontendUrl)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
