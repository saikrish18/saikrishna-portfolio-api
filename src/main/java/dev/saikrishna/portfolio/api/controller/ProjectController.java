package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.project.ProjectResponse;
import dev.saikrishna.portfolio.api.service.ProjectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "Projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> list(
        @RequestParam(required = false) Boolean featured,
        @RequestParam(required = false) String previewToken
    ) {
        return projectService.listPublic(featured, previewToken);
    }

    @GetMapping("/{slug}")
    public ProjectResponse getBySlug(@PathVariable String slug) {
        return projectService.getPublicBySlug(slug);
    }
}
