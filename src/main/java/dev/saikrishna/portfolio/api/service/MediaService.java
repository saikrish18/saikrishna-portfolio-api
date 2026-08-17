package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.config.StorageProperties;
import dev.saikrishna.portfolio.api.dto.media.MediaCreateRequest;
import dev.saikrishna.portfolio.api.dto.media.MediaResponse;
import dev.saikrishna.portfolio.api.dto.media.PresignRequest;
import dev.saikrishna.portfolio.api.dto.media.PresignResponse;
import dev.saikrishna.portfolio.api.entity.Media;
import dev.saikrishna.portfolio.api.exception.ResourceInUseException;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.exception.ValidationException;
import dev.saikrishna.portfolio.api.mapper.MediaMapper;
import dev.saikrishna.portfolio.api.repository.MediaRepository;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service
@Transactional(readOnly = true)
public class MediaService {

    private static final Set<String> ALLOWED_MIME_TYPES =
        Set.of("image/jpeg", "image/png", "image/webp", "image/gif", "image/svg+xml", "application/pdf");
    private static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;
    private static final Duration UPLOAD_URL_TTL = Duration.ofMinutes(10);

    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties storageProperties;

    public MediaService(
        MediaRepository mediaRepository,
        MediaMapper mediaMapper,
        S3Client s3Client,
        S3Presigner s3Presigner,
        StorageProperties storageProperties
    ) {
        this.mediaRepository = mediaRepository;
        this.mediaMapper = mediaMapper;
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.storageProperties = storageProperties;
    }

    public List<MediaResponse> list() {
        return mediaRepository.findAllByOrderByCreatedAtDesc().stream().map(mediaMapper::toResponse).toList();
    }

    public PresignResponse presign(PresignRequest request) {
        validate(request.mimeType(), request.sizeBytes());

        String storageKey = "media/" + UUID.randomUUID() + "-" + sanitize(request.fileName());

        var putObjectRequest = PutObjectRequest.builder()
            .bucket(storageProperties.getBucket())
            .key(storageKey)
            .contentType(request.mimeType())
            .build();

        var presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(UPLOAD_URL_TTL)
            .putObjectRequest(putObjectRequest)
            .build();

        var presigned = s3Presigner.presignPutObject(presignRequest);

        return new PresignResponse(presigned.url().toString(), storageKey, buildPublicUrl(storageKey));
    }

    @Transactional
    public MediaResponse create(MediaCreateRequest request) {
        validate(request.mimeType(), request.sizeBytes());

        var media = new Media();
        media.setFileName(request.fileName());
        media.setStorageKey(request.storageKey());
        media.setUrl(buildPublicUrl(request.storageKey()));
        media.setMimeType(request.mimeType());
        media.setSizeBytes(request.sizeBytes());
        media.setAltText(request.altText());

        // @CreationTimestamp populates createdAt only once the INSERT actually executes,
        // not at persist() time — without a flush, the response below would show null for
        // a field that's already correctly stored (same category as the earlier id-timing bugs).
        return mediaMapper.toResponse(mediaRepository.saveAndFlush(media));
    }

    @Transactional
    public void delete(UUID id) {
        var media = mediaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No media with id " + id));

        try {
            mediaRepository.delete(media);
            mediaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResourceInUseException(
                "This file is still linked from a profile or project — replace it there first, then delete it.");
        }

        s3Client.deleteObject(DeleteObjectRequest.builder()
            .bucket(storageProperties.getBucket())
            .key(media.getStorageKey())
            .build());
    }

    private void validate(String mimeType, long sizeBytes) {
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new ValidationException("Unsupported file type: " + mimeType);
        }
        if (sizeBytes > MAX_SIZE_BYTES) {
            throw new ValidationException("File too large — the limit is 10MB.");
        }
    }

    private String buildPublicUrl(String storageKey) {
        String base = storageProperties.getPublicUrlBase();
        if (base == null || base.isBlank()) {
            throw new IllegalStateException(
                "STORAGE_PUBLIC_URL_BASE is not configured — enable public access on the R2 bucket first.");
        }
        return base.replaceAll("/$", "") + "/" + storageKey;
    }

    private String sanitize(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
