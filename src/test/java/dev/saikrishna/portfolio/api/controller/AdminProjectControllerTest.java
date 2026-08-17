package dev.saikrishna.portfolio.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.saikrishna.portfolio.api.dto.project.ProjectRequest;
import dev.saikrishna.portfolio.api.entity.Role;
import dev.saikrishna.portfolio.api.entity.User;
import dev.saikrishna.portfolio.api.repository.UserRepository;
import dev.saikrishna.portfolio.api.security.JwtService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Runs through MockMvc's in-process dispatcher so @Transactional rolls back every write —
 * a real Project row is created and published against the actual dev database each run,
 * and none of it survives past the test method.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminProjectControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtService jwtService;
    @Autowired private ObjectMapper objectMapper;

    private String adminToken;

    @BeforeEach
    void setUp() {
        var admin = new User();
        admin.setEmail("project-test-" + UUID.randomUUID() + "@example.com");
        admin.setPasswordHash("{noop}unused-in-this-test-class");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        adminToken = jwtService.issueToken(admin.getId().toString(), Role.ADMIN.name());
    }

    private ProjectRequest sampleRequest(String slug) {
        return new ProjectRequest(
            "Test Project", slug, "short description", "long description", "Test Co", "Engineer",
            null, null, "Type", List.of("Enterprise"), false, null, null, false,
            null, null, List.of(), null, List.of());
    }

    @Test
    void createProject_startsAsDraft_thenPublishUnpublishArchiveLifecycle() throws Exception {
        String slug = "test-project-" + UUID.randomUUID();

        var createResponse = mockMvc.perform(post("/api/v1/admin/projects")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest(slug))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.slug").value(slug))
            .andReturn();

        String id = objectMapper.readTree(createResponse.getResponse().getContentAsString()).get("id").asText();

        // A draft project must not be visible on the public endpoint.
        mockMvc.perform(get("/api/v1/projects/" + slug))
            .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/admin/projects/" + id + "/publish")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"));

        // Now that it's published, the public endpoint must serve it.
        mockMvc.perform(get("/api/v1/projects/" + slug))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Test Project"));

        mockMvc.perform(patch("/api/v1/admin/projects/" + id + "/unpublish")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DRAFT"));

        mockMvc.perform(get("/api/v1/projects/" + slug))
            .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/v1/admin/projects/" + id)
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/admin/projects/" + id)
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ARCHIVED"));
    }

    @Test
    void createProject_withDuplicateSlug_returns409() throws Exception {
        String slug = "duplicate-slug-" + UUID.randomUUID();

        mockMvc.perform(post("/api/v1/admin/projects")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest(slug))))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/admin/projects")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest(slug))))
            .andExpect(status().isConflict());
    }

    @Test
    void createProject_withBlankTitle_returns400() throws Exception {
        var invalid = new ProjectRequest(
            "", "some-slug-" + UUID.randomUUID(), null, null, null, null, null, null, null,
            List.of(), false, null, null, false, null, null, List.of(), null, List.of());

        mockMvc.perform(post("/api/v1/admin/projects")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createProject_withInvalidSlugFormat_returns400() throws Exception {
        var invalid = sampleRequest("Not A Valid Slug!!");

        mockMvc.perform(post("/api/v1/admin/projects")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createProject_withoutAuthToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/admin/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest("no-auth-" + UUID.randomUUID()))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void featureAndUnfeature_toggleTheFlagOnTheAdminListing() throws Exception {
        String slug = "feature-toggle-" + UUID.randomUUID();
        var createResponse = mockMvc.perform(post("/api/v1/admin/projects")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest(slug))))
            .andExpect(status().isCreated())
            .andReturn();
        String id = objectMapper.readTree(createResponse.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(patch("/api/v1/admin/projects/" + id + "/feature")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.featured").value(true));

        mockMvc.perform(patch("/api/v1/admin/projects/" + id + "/unfeature")
                .header("Authorization", "Bearer " + adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.featured").value(false));
    }
}
