package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceResponse;
import dev.saikrishna.portfolio.api.service.AiExperienceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ai-experience")
@Tag(name = "AI Experience")
public class AiExperienceController {

    private final AiExperienceService aiExperienceService;

    public AiExperienceController(AiExperienceService aiExperienceService) {
        this.aiExperienceService = aiExperienceService;
    }

    @GetMapping
    public List<AiExperienceResponse> list() {
        return aiExperienceService.listPublic();
    }
}
