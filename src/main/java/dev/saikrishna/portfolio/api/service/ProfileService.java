package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.profile.ProfileRequest;
import dev.saikrishna.portfolio.api.dto.profile.ProfileResponse;
import dev.saikrishna.portfolio.api.entity.Media;
import dev.saikrishna.portfolio.api.entity.Profile;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.ProfileMapper;
import dev.saikrishna.portfolio.api.repository.MediaRepository;
import dev.saikrishna.portfolio.api.repository.ProfileRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Profile is a singleton — one row, seeded in V2, never created or deleted through the API. */
@Service
@Transactional(readOnly = true)
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final MediaRepository mediaRepository;
    private final ProfileMapper profileMapper;

    public ProfileService(ProfileRepository profileRepository, MediaRepository mediaRepository, ProfileMapper profileMapper) {
        this.profileRepository = profileRepository;
        this.mediaRepository = mediaRepository;
        this.profileMapper = profileMapper;
    }

    public ProfileResponse get() {
        return profileMapper.toResponse(findTheProfile());
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "Profile")
    public ProfileResponse update(ProfileRequest request) {
        var profile = findTheProfile();
        profileMapper.applyRequest(request, profile);
        profile.setResumeMedia(resolveMedia(request.resumeMediaId()));
        profile.setProfileImageMedia(resolveMedia(request.profileImageMediaId()));
        return profileMapper.toResponse(profile);
    }

    private Media resolveMedia(UUID mediaId) {
        if (mediaId == null) {
            return null;
        }
        return mediaRepository.findById(mediaId)
            .orElseThrow(() -> new ResourceNotFoundException("No media with id " + mediaId));
    }

    private Profile findTheProfile() {
        return profileRepository.findAll().stream().findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("No profile row exists — this should never happen."));
    }
}
