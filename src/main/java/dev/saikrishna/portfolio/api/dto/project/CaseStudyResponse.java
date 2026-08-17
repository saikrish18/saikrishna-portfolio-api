package dev.saikrishna.portfolio.api.dto.project;

import java.util.List;

public record CaseStudyResponse(
    String challenge,
    String architectureNote,
    List<String> keyAreas,
    String diagramKey
) {}
