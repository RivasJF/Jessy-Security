package dev.rivasjf.jessysecurity.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body to log in an existing user")
public record LoginRequestDto (
        @NotBlank(message = "Username cannot be empty")
        @Email(message = "Email must to be valid")
        @Schema(description = "User email", example = "jessy@example.com")
        String email,
        @NotBlank(message = "PublicKey cannot be empty")
        @Schema(description = "Public key (client-derived password hash)", example = "a1b2c3...")
        String publicKey
){
        public LoginRequestDto {
                if (email != null) email = email.trim();
                if (publicKey != null) publicKey = publicKey.trim();
        }
}
