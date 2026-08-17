package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.experience.ExperienceRequest;
import dev.saikrishna.portfolio.api.dto.experience.ExperienceResponse;
import dev.saikrishna.portfolio.api.service.ExperienceService;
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
@RequestMapping("/api/v1/admin/experience")
@Tag(name = "Experience")
@SecurityRequirement(name = "bearerAuth")
public class AdminExperienceController {

    private final ExperienceService experienceService;

    public AdminExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping
    public List<ExperienceResponse> list() {
        return experienceService.listAdmin();
    }

    @GetMapping("/{id}")
    public ExperienceResponse get(@PathVariable UUID id) {
        return experienceService.getAdmin(id);
    }

    @PostMapping
    public ResponseEntity<ExperienceResponse> create(@Valid @RequestBody ExperienceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(experienceService.create(request));
    }

    @PutMapping("/{id}")
    public ExperienceResponse update(@PathVariable UUID id, @Valid @RequestBody ExperienceRequest request) {
        return experienceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        experienceService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public ExperienceResponse publish(@PathVariable UUID id) {
        return experienceService.publish(id);
    }

    @PatchMapping("/{id}/unpublish")
    public ExperienceResponse unpublish(@PathVariable UUID id) {
        return experienceService.unpublish(id);
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@Valid @RequestBody ReorderRequest request) {
        experienceService.reorder(request);
        return ResponseEntity.noContent().build();
    }
}
