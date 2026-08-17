package dev.saikrishna.portfolio.api.dto.project;

import java.time.Instant;

public record PreviewTokenResponse(String token, Instant expiresAt) {}
