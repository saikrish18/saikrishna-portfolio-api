package dev.saikrishna.portfolio.api.dto.media;

/** uploadUrl: PUT the raw file bytes here directly from the browser. storageKey: pass back
 *  unchanged to POST /api/v1/admin/media once the PUT succeeds, to register the record. */
public record PresignResponse(String uploadUrl, String storageKey, String publicUrl) {}
