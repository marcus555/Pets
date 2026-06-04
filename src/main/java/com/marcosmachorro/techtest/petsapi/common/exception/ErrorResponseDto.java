package com.marcosmachorro.techtest.petsapi.common.exception;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Standard error response")
public class ErrorResponseDto {

    @Schema(description = "Error timestamp", example = "2026-06-04T21:30:00-06:00")
    private final OffsetDateTime timestamp;

    @Schema(description = "HTTP status code", example = "404")
    private final int status;

    @Schema(description = "HTTP reason phrase", example = "Not Found")
    private final String error;

    @Schema(description = "Error message", example = "Pet not found with id: 10000023")
    private final String message;

    @Schema(description = "Request path", example = "/api/pet/10000023")
    private final String path;
}
