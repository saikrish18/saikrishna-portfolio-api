package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.media.MediaCreateRequest;
import dev.saikrishna.portfolio.api.dto.media.MediaResponse;
import dev.saikrishna.portfolio.api.dto.media.PresignRequest;
import dev.saikrishna.portfolio.api.dto.media.PresignResponse;
import dev.saikrishna.portfolio.api.service.MediaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/media")
@Tag(name = "Media")
@SecurityRequirement(name = "bearerAuth")
public class AdminMediaController {

    private final MediaService mediaService;

    public AdminMediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping
    public List<MediaResponse> list() {
        return mediaService.list();
    }

    @PostMapping("/presign")
    public PresignResponse presign(@Valid @RequestBody PresignRequest request) {
        return mediaService.presign(request);
    }

    @PostMapping
    public ResponseEntity<MediaResponse> create(@Valid @RequestBody MediaCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mediaService.create(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        mediaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
