package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.media.MediaResponse;
import dev.saikrishna.portfolio.api.entity.Media;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MediaMapper {
    MediaResponse toResponse(Media media);
}
