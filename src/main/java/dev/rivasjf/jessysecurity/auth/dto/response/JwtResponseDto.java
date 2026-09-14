package dev.rivasjf.jessysecurity.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Access token issued after a successful authentication")
public record JwtResponseDto(
        @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqZXNzeSJ9.x")
        String access_token
) {

    public static JwtResponseDto create(String access_token) {
        return new JwtResponseDto(access_token);
    }
}
