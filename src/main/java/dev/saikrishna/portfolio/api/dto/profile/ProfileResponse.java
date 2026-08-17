package dev.saikrishna.portfolio.api.dto.profile;

public record ProfileResponse(
    String name,
    String title,
    String headline,
    String shortBio,
    String longBio,
    String location,
    String availability,
    String relocationStatus,
    String email,
    String linkedinUrl,
    String githubUrl,
    String yearsOfExperience,
    String resumeUrl,
    String profileImageUrl
) {}
