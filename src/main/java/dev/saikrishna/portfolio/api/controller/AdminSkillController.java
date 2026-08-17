package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.skill.SkillRequest;
import dev.saikrishna.portfolio.api.dto.skill.SkillResponse;
import dev.saikrishna.portfolio.api.service.SkillService;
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
@RequestMapping("/api/v1/admin/skills")
@Tag(name = "Skills")
@SecurityRequirement(name = "bearerAuth")
public class AdminSkillController {

    private final SkillService skillService;

    public AdminSkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping
    public List<SkillResponse> list() {
        return skillService.listAdmin();
    }

    @GetMapping("/{id}")
    public SkillResponse get(@PathVariable UUID id) {
        return skillService.getAdmin(id);
    }

    @PostMapping
    public ResponseEntity<SkillResponse> create(@Valid @RequestBody SkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(skillService.create(request));
    }

    @PutMapping("/{id}")
    public SkillResponse update(@PathVariable UUID id, @Valid @RequestBody SkillRequest request) {
        return skillService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        skillService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public SkillResponse publish(@PathVariable UUID id) {
        return skillService.publish(id);
    }

    @PatchMapping("/{id}/unpublish")
    public SkillResponse unpublish(@PathVariable UUID id) {
        return skillService.unpublish(id);
    }

    @PatchMapping("/{id}/feature")
    public SkillResponse feature(@PathVariable UUID id) {
        return skillService.feature(id);
    }

    @PatchMapping("/{id}/unfeature")
    public SkillResponse unfeature(@PathVariable UUID id) {
        return skillService.unfeature(id);
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@Valid @RequestBody ReorderRequest request) {
        skillService.reorder(request);
        return ResponseEntity.noContent().build();
    }
}
