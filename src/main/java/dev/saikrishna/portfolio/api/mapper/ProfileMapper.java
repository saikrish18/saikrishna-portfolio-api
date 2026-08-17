package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.profile.ProfileRequest;
import dev.saikrishna.portfolio.api.dto.profile.ProfileResponse;
import dev.saikrishna.portfolio.api.entity.Profile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    @Mapping(target = "resumeUrl", source = "resumeMedia.url")
    @Mapping(target = "profileImageUrl", source = "profileImageMedia.url")
    ProfileResponse toResponse(Profile profile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "resumeMedia", ignore = true)
    @Mapping(target = "profileImageMedia", ignore = true)
    void applyRequest(ProfileRequest request, @MappingTarget Profile profile);
}
