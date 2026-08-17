package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusResponse;
import dev.saikrishna.portfolio.api.service.EngineeringFocusService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/engineering-focus")
@Tag(name = "Engineering Focus")
public class EngineeringFocusController {

    private final EngineeringFocusService engineeringFocusService;

    public EngineeringFocusController(EngineeringFocusService engineeringFocusService) {
        this.engineeringFocusService = engineeringFocusService;
    }

    @GetMapping
    public List<EngineeringFocusResponse> list() {
        return engineeringFocusService.listPublic();
    }
}
