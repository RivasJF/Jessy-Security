package dev.rivasjf.jessysecurity.common.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Error response body returned by the API")
public record ApiErrorResponse(
        @Schema(description = "Human readable error message", example = "Refresh token is missing")
        String message,
        @Schema(description = "Additional details about the error")
        Object details
) {
}
