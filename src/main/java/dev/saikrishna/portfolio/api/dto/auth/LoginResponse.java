package dev.saikrishna.portfolio.api.dto.auth;

import java.time.Instant;

public record LoginResponse(String token, Instant expiresAt) {}
