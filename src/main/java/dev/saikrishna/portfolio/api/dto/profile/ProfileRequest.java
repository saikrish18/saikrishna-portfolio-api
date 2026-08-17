package dev.saikrishna.portfolio.api.dto.profile;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public record ProfileRequest(
    @NotBlank String name,
    @NotBlank String title,
    @NotBlank String headline,
    String shortBio,
    String longBio,
    String location,
    String availability,
    String relocationStatus,
    @NotBlank @Email String email,
    String linkedinUrl,
    String githubUrl,
    String yearsOfExperience,
    UUID resumeMediaId,
    UUID profileImageMediaId
) {}
