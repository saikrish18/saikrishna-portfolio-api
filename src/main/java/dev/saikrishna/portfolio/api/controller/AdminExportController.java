package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.export.PortfolioExportResponse;
import dev.saikrishna.portfolio.api.service.ExportService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/export")
@Tag(name = "Export")
@SecurityRequirement(name = "bearerAuth")
public class AdminExportController {

    private final ExportService exportService;

    public AdminExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping
    public PortfolioExportResponse export() {
        return exportService.export();
    }
}
