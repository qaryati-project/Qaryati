package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.entity.Source;
import com.qaryati.qaryati.enums.SourceType;

import java.time.OffsetDateTime;

public record SourceResponse(
        Long id,
        String title,
        SourceType sourceType,
        String author,
        String publisher,
        Integer publicationYear,
        String url,
        String createdBy,
        OffsetDateTime createdAt
) {

    public static SourceResponse from(Source source) {
        return new SourceResponse(
                source.getId(),
                source.getTitle(),
                source.getSourceType(),
                source.getAuthor(),
                source.getPublisher(),
                source.getPublicationYear(),
                source.getUrl(),
                source.getCreatedBy(),
                source.getCreatedAt()
        );
    }
}
