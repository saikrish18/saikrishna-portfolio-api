package dev.saikrishna.portfolio.api.controller;

import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.service.TechnologyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/technologies")
@Tag(name = "Technologies")
public class TechnologyController {

    private final TechnologyService technologyService;

    public TechnologyController(TechnologyService technologyService) {
        this.technologyService = technologyService;
    }

    @GetMapping
    public List<TechnologyResponse> list() {
        return technologyService.listPublic();
    }
}
