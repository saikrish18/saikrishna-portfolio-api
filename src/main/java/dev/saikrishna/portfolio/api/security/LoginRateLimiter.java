package dev.saikrishna.portfolio.api.security;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Simple in-memory fixed-window limiter on failed login attempts per client IP.
 * A single-instance deployment with one admin user doesn't justify Redis/Bucket4j —
 * this is the "where practical" version of the spec's rate-limiting requirement.
 */
@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_SECONDS = 15 * 60;

    private final ConcurrentHashMap<String, List<Instant>> failuresByIp = new ConcurrentHashMap<>();

    public boolean isBlocked(String ip) {
        return recentFailures(ip).size() >= MAX_ATTEMPTS;
    }

    public void recordFailure(String ip) {
        failuresByIp.computeIfAbsent(ip, k -> new java.util.concurrent.CopyOnWriteArrayList<>())
            .add(Instant.now());
    }

    public void recordSuccess(String ip) {
        failuresByIp.remove(ip);
    }

    private List<Instant> recentFailures(String ip) {
        Instant cutoff = Instant.now().minusSeconds(WINDOW_SECONDS);
        var attempts = failuresByIp.get(ip);
        if (attempts == null) {
            return List.of();
        }
        attempts.removeIf(instant -> instant.isBefore(cutoff));
        return attempts;
    }
}
