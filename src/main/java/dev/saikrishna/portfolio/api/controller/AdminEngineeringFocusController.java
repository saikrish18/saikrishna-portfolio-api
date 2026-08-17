package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusRequest;
import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusResponse;
import dev.saikrishna.portfolio.api.service.EngineeringFocusService;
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
@RequestMapping("/api/v1/admin/engineering-focus")
@Tag(name = "Engineering Focus")
@SecurityRequirement(name = "bearerAuth")
public class AdminEngineeringFocusController {

    private final EngineeringFocusService engineeringFocusService;

    public AdminEngineeringFocusController(EngineeringFocusService engineeringFocusService) {
        this.engineeringFocusService = engineeringFocusService;
    }

    @GetMapping
    public List<EngineeringFocusResponse> list() {
        return engineeringFocusService.listAdmin();
    }

    @GetMapping("/{id}")
    public EngineeringFocusResponse get(@PathVariable UUID id) {
        return engineeringFocusService.getAdmin(id);
    }

    @PostMapping
    public ResponseEntity<EngineeringFocusResponse> create(@Valid @RequestBody EngineeringFocusRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(engineeringFocusService.create(request));
    }

    @PutMapping("/{id}")
    public EngineeringFocusResponse update(@PathVariable UUID id, @Valid @RequestBody EngineeringFocusRequest request) {
        return engineeringFocusService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        engineeringFocusService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public EngineeringFocusResponse publish(@PathVariable UUID id) {
        return engineeringFocusService.publish(id);
    }

    @PatchMapping("/{id}/unpublish")
    public EngineeringFocusResponse unpublish(@PathVariable UUID id) {
        return engineeringFocusService.unpublish(id);
    }

    @PatchMapping("/{id}/feature")
    public EngineeringFocusResponse feature(@PathVariable UUID id) {
        return engineeringFocusService.feature(id);
    }

    @PatchMapping("/{id}/unfeature")
    public EngineeringFocusResponse unfeature(@PathVariable UUID id) {
        return engineeringFocusService.unfeature(id);
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@Valid @RequestBody ReorderRequest request) {
        engineeringFocusService.reorder(request);
        return ResponseEntity.noContent().build();
    }
}
