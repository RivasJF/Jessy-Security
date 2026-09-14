package dev.rivasjf.jessysecurity.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "Public salt associated with a user account")
public record SaltResponseDto(
        @Schema(description = "Email of the user", example = "jessy@example.com")
        String email,
        @Schema(description = "Public salt value", example = "s5t6u7...")
        String salt
) {
}
