package dev.rivasjf.jessysecurity.account.dto.request;

import dev.rivasjf.jessysecurity.account.entitie.CategoryAccount;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AccountRegisterRequestDto (
        @NotBlank(message = "Title cannot be empty")
        @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
        String title,
        @NotBlank(message = "Username cannot be empty")
        @Size(min = 1, max = 100, message = "Username must be between 1 and 100 characters")
        String username,
        @Size(min = 1, max = 255, message = "Description must be between 1 and 255 characters")
        String description,
        @NotNull(message = "Category cannot be empty")
        CategoryAccount category,
        @Valid
        List<AccountAdditionalInformationRegisterRequestDto> additionalInformation
) {
    public AccountRegisterRequestDto {
        if (title != null) title = title.trim();
        if (username != null) username = username.trim();
        if (description != null) description = description.trim();
    }
}
