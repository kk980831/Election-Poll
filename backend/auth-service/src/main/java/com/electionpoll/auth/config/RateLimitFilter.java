package com.electionpoll.auth.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fixed-window rate limiter, keyed by client IP, applied to the
 * registration/verification endpoints only. This in-memory version is
 * fine for a single instance / demo; for a multi-instance production
 * deployment behind an AWS ALB, back this with a shared store (DynamoDB
 * with TTL, or ElastiCache Redis) so limits apply across all instances,
 * and layer AWS WAF rate-based rules in front as a second line of defense.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_WINDOW = 10;
    private static final long WINDOW_MS = 60_000L;

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    private record Window(AtomicInteger count, long windowStart) {}

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        if (!path.startsWith("/api/auth/register") && !path.startsWith("/api/auth/verify")) {
            chain.doFilter(request, response);
            return;
        }

        String clientIp = clientIp(request);
        long now = Instant.now().toEpochMilli();

        Window window = windows.compute(clientIp, (ip, existing) -> {
            if (existing == null || now - existing.windowStart() > WINDOW_MS) {
                return new Window(new AtomicInteger(1), now);
            }
            existing.count().incrementAndGet();
            return existing;
        });

        if (window.count().get() > MAX_REQUESTS_PER_WINDOW) {
            response.setStatus(429);
            response.getWriter().write("{\"error\":\"Too many attempts. Try again later.\"}");
            return;
        }

        chain.doFilter(request, response);
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}
