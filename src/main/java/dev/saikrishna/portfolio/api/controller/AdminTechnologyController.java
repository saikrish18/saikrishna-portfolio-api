package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyRequest;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.service.TechnologyService;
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
@RequestMapping("/api/v1/admin/technologies")
@Tag(name = "Technologies")
@SecurityRequirement(name = "bearerAuth")
public class AdminTechnologyController {

    private final TechnologyService technologyService;

    public AdminTechnologyController(TechnologyService technologyService) {
        this.technologyService = technologyService;
    }

    @GetMapping
    public List<TechnologyResponse> list() {
        return technologyService.listAdmin();
    }

    @GetMapping("/{id}")
    public TechnologyResponse get(@PathVariable UUID id) {
        return technologyService.getAdmin(id);
    }

    @PostMapping
    public ResponseEntity<TechnologyResponse> create(@Valid @RequestBody TechnologyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(technologyService.create(request));
    }

    @PutMapping("/{id}")
    public TechnologyResponse update(@PathVariable UUID id, @Valid @RequestBody TechnologyRequest request) {
        return technologyService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable UUID id) {
        technologyService.archive(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/feature")
    public TechnologyResponse feature(@PathVariable UUID id) {
        return technologyService.feature(id);
    }

    @PatchMapping("/{id}/unfeature")
    public TechnologyResponse unfeature(@PathVariable UUID id) {
        return technologyService.unfeature(id);
    }

    @PatchMapping("/reorder")
    public ResponseEntity<Void> reorder(@Valid @RequestBody ReorderRequest request) {
        technologyService.reorder(request);
        return ResponseEntity.noContent().build();
    }
}
