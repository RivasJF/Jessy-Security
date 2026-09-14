package dev.rivasjf.jessysecurity.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body to create a new user account")
public record UserRegisterRequestDto (
        @NotBlank(message = "Username cannot be empty")
        @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
        @Schema(description = "Desired username", example = "jessy", minLength = 3, maxLength = 30)
        String username,

        @NotBlank(message = "Email cannot be empty")
        @Email(message = "Invalid email format")
        @Schema(description = "User email", example = "jessy@example.com")
        String email,

        @NotBlank(message = "Password cannot be empty")
        @Schema(description = "Public key (client-derived password hash)", example = "a1b2c3...")
        String publicKey,

        @NotBlank(message = "Public salt cannot be empty")
        @Schema(description = "Public salt used to derive the password hash", example = "s5t6u7...")
        String publicSalt


) {
        public UserRegisterRequestDto {
                if (username != null) username = username.trim();
                if (email != null) email = email.trim();
                if (publicKey != null) publicKey = publicKey.trim();
                if (publicSalt != null) publicSalt = publicSalt.trim();
        }
}