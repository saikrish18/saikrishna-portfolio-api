package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceRequest;
import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceResponse;
import dev.saikrishna.portfolio.api.dto.aiexperience.WorkflowStepRequest;
import dev.saikrishna.portfolio.api.dto.aiexperience.WorkflowStepResponse;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.service.AiExperienceService;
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
@RequestMapping("/api/v1/admin/ai-experience")
@Tag(name = "AI Experience")
@SecurityRequirement(name = "bearerAuth")
public class AdminAiExperienceController {

    private final AiExperienceService aiExperienceService;

    public AdminAiExperienceController(AiExperienceService aiExperienceService) {
        this.aiExperienceService = aiExperienceService;
    }

    @GetMapping
    public List<AiExperienceResponse> list() {
        return aiExperienceService.listAdmin();
    }

    @GetMapping("/{id}")
    public AiExperienceResponse get(@PathVariable UUID id) {
        return aiExperienceService.getAdmin(id);
    }

    @PostMapping
    public ResponseEntity<AiExperienceResponse> create(@Valid @RequestBody AiExperienceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aiExperienceService.create(request));
    }

    @PutMapping("/{id}")
    public AiExperienceResponse update(@PathVariable UUID id, @Valid @RequestBody AiExperienceRequest request) {
        return aiExperienceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        aiExperienceService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public AiExperienceResponse publish(@PathVariable UUID id) {
        return aiExperienceService.publish(id);
    }

    @PatchMapping("/{id}/unpublish")
    public AiExperienceResponse unpublish(@PathVariable UUID id) {
        return aiExperienceService.unpublish(id);
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@Valid @RequestBody ReorderRequest request) {
        aiExperienceService.reorder(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/workflow-steps")
    public ResponseEntity<WorkflowStepResponse> addWorkflowStep(@PathVariable UUID id, @Valid @RequestBody WorkflowStepRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(aiExperienceService.addWorkflowStep(id, request));
    }

    @PutMapping("/{id}/workflow-steps/{stepId}")
    public WorkflowStepResponse updateWorkflowStep(
        @PathVariable UUID id,
        @PathVariable UUID stepId,
        @Valid @RequestBody WorkflowStepRequest request
    ) {
        return aiExperienceService.updateWorkflowStep(id, stepId, request);
    }

    @DeleteMapping("/{id}/workflow-steps/{stepId}")
    public ResponseEntity<Void> deleteWorkflowStep(@PathVariable UUID id, @PathVariable UUID stepId) {
        aiExperienceService.deleteWorkflowStep(id, stepId);
        return ResponseEntity.noContent().build();
    }
}
