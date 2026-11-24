package com.qaryati.qaryati.dto;

import com.qaryati.qaryati.enums.SourceType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SourceRequest(

        @NotBlank(message = "Source title is required")
        @Size(max = 300, message = "Source title must be at most 300 characters")
        String title,

        @NotNull(message = "Source type is required")
        SourceType sourceType,

        @Size(max = 200, message = "Author must be at most 200 characters")
        String author,

        @Size(max = 200, message = "Publisher must be at most 200 characters")
        String publisher,

        @Min(value = 1000, message = "Publication year must be 1000 or later")
        @Max(value = 2100, message = "Publication year must be 2100 or earlier")
        Integer publicationYear,

        @Size(max = 500, message = "URL must be at most 500 characters")
        @Pattern(regexp = "^https?://.+", message = "URL must start with http:// or https://")
        String url

) {
}
