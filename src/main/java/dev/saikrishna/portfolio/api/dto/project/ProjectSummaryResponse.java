package dev.saikrishna.portfolio.api.dto.project;

import java.util.UUID;

/** Minimal project reference used when another entity just links to a project (Experience, AI Experience). */
public record ProjectSummaryResponse(UUID id, String title, String slug) {}
