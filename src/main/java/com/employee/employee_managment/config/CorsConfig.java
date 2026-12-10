package com.employee.employee_managment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * CORS configuration for the Angular frontend.
 *
 * <p>Reads extra origins from {@code app.cors.allowed-origins} (env {@code CORS_ORIGINS}),
 * but ALWAYS allows local development and hosted frontends on Netlify / Railway so that
 * POST / PUT / DELETE requests from a deployed frontend are not rejected with
 * "Invalid CORS request".</p>
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] allowedOriginPatterns;

    public CorsConfig(@Value("${app.cors.allowed-origins:http://localhost:4200}") String[] configuredOrigins) {
        Set<String> patterns = new LinkedHashSet<>();
        // Always allow local dev and the common hosted frontend domains.
        patterns.add("http://localhost:*");
        patterns.add("http://127.0.0.1:*");
        patterns.add("https://*.netlify.app");
        patterns.add("https://*.railway.app");
        for (String origin : configuredOrigins) {
            if (origin != null && !origin.isBlank() && !"*".equals(origin.trim())) {
                patterns.add(origin.trim());
            }
        }
        this.allowedOriginPatterns = patterns.toArray(new String[0]);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedOriginPatterns)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Disposition")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
