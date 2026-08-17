package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.skill.SkillResponse;
import dev.saikrishna.portfolio.api.service.SkillService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/skills")
@Tag(name = "Skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public List<SkillResponse> list() {
        return skillService.listPublic();
    }
}
