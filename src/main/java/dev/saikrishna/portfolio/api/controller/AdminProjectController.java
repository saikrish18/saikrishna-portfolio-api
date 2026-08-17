package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.project.HighlightRequest;
import dev.saikrishna.portfolio.api.dto.project.HighlightResponse;
import dev.saikrishna.portfolio.api.dto.project.ImageRequest;
import dev.saikrishna.portfolio.api.dto.project.ImageResponse;
import dev.saikrishna.portfolio.api.dto.project.PreviewTokenResponse;
import dev.saikrishna.portfolio.api.dto.project.ProjectRequest;
import dev.saikrishna.portfolio.api.dto.project.ProjectResponse;
import dev.saikrishna.portfolio.api.service.ProjectService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/projects")
@Tag(name = "Projects")
@SecurityRequirement(name = "bearerAuth")
public class AdminProjectController {

    private final ProjectService projectService;

    public AdminProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> list() {
        return projectService.listAdmin();
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable UUID id) {
        return projectService.getAdmin(id);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request));
    }

    @PutMapping("/{id}")
    public ProjectResponse update(@PathVariable UUID id, @Valid @RequestBody ProjectRequest request) {
        return projectService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        projectService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public ProjectResponse publish(@PathVariable UUID id) {
        return projectService.publish(id);
    }

    @PatchMapping("/{id}/unpublish")
    public ProjectResponse unpublish(@PathVariable UUID id) {
        return projectService.unpublish(id);
    }

    @PatchMapping("/{id}/feature")
    public ProjectResponse feature(@PathVariable UUID id) {
        return projectService.feature(id);
    }

    @PatchMapping("/{id}/unfeature")
    public ProjectResponse unfeature(@PathVariable UUID id) {
        return projectService.unfeature(id);
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@Valid @RequestBody ReorderRequest request) {
        projectService.reorder(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/preview-token")
    public PreviewTokenResponse previewToken(@PathVariable UUID id) {
        return projectService.generatePreviewToken(id);
    }

    @PostMapping("/{id}/highlights")
    public ResponseEntity<HighlightResponse> addHighlight(@PathVariable UUID id, @Valid @RequestBody HighlightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addHighlight(id, request));
    }

    @PutMapping("/{id}/highlights/{highlightId}")
    public HighlightResponse updateHighlight(
        @PathVariable UUID id,
        @PathVariable UUID highlightId,
        @Valid @RequestBody HighlightRequest request
    ) {
        return projectService.updateHighlight(id, highlightId, request);
    }

    @DeleteMapping("/{id}/highlights/{highlightId}")
    public ResponseEntity<Void> deleteHighlight(@PathVariable UUID id, @PathVariable UUID highlightId) {
        projectService.deleteHighlight(id, highlightId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/images")
    public ResponseEntity<ImageResponse> addImage(@PathVariable UUID id, @Valid @RequestBody ImageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addImage(id, request));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable UUID id, @PathVariable UUID imageId) {
        projectService.deleteImage(id, imageId);
        return ResponseEntity.noContent().build();
    }
}
