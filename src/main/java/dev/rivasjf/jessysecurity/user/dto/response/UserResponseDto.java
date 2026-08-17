package dev.rivasjf.jessysecurity.user.dto.response;

public record UserResponseDto(
    String id,
    String username,
    String email,
    String createdAt
) {}
