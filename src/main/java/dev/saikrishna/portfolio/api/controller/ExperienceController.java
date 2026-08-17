package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.experience.ExperienceResponse;
import dev.saikrishna.portfolio.api.service.ExperienceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/experience")
@Tag(name = "Experience")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping
    public List<ExperienceResponse> list() {
        return experienceService.listPublic();
    }
}
