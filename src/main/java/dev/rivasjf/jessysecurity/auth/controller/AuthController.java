package dev.rivasjf.jessysecurity.auth.controller;

import dev.rivasjf.jessysecurity.auth.dto.*;
import dev.rivasjf.jessysecurity.auth.dto.request.LoginRequestDto;
import dev.rivasjf.jessysecurity.auth.dto.request.UserRegisterRequestDto;
import dev.rivasjf.jessysecurity.auth.dto.response.JwtResponseDto;
import dev.rivasjf.jessysecurity.auth.dto.response.SaltResponseDto;
import dev.rivasjf.jessysecurity.common.Dto.ApiErrorResponse;
import dev.rivasjf.jessysecurity.auth.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Registro, login, refresh de tokens y obtención de salt")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a new user",
            description = "Creates a user account and returns an access token. Sets a refresh token as an HttpOnly cookie in the Set-Cookie header.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User registered successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JwtResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email or username already in use",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<JwtResponseDto> register(@Valid @RequestBody UserRegisterRequestDto request) {
        AuthenticationTokenDto jwtResponseDto = authService.register(request);
        ResponseCookie refreshTokenCOOKIE = this.authService.createResponseCookie(jwtResponseDto.refresh_token());
        JwtResponseDto response = JwtResponseDto.create(jwtResponseDto.access_token());
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(
                HttpStatus.CREATED,
                response,
                HttpHeaders.SET_COOKIE,
                refreshTokenCOOKIE.toString());
    }

    @Operation(summary = "Log in an existing user",
            description = "Authenticates a user with email and public key. Returns a new access token and sets a refresh token as an HttpOnly cookie in the Set-Cookie header.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JwtResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        AuthenticationTokenDto jwtResponseDto = this.authService.login(request);
        ResponseCookie refreshTokenCOOKIE = this.authService.createResponseCookie(jwtResponseDto.refresh_token());
        JwtResponseDto response = JwtResponseDto.create(jwtResponseDto.access_token());
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(
                HttpStatus.OK,
                response,
                HttpHeaders.SET_COOKIE,
                refreshTokenCOOKIE.toString());
    }

    @Operation(summary = "Refresh the access token",
            description = "Exchanges a valid refresh token (sent as the 'refreshToken' cookie) for a new access token. The refresh token is read from the HttpOnly cookie.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "New access token issued",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JwtResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Refresh token missing",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Refresh token invalid or expired",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @Parameter(description = "Value of the HttpOnly 'refreshToken' cookie", required = true)
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {
        if (refreshToken == null) {
            return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.error(
                    HttpStatus.BAD_REQUEST,
                    "Refresh token is missing",
                    null);
        }
        AuthenticationTokenDto jwtResponseDto = this.authService.refresh(refreshToken);
        JwtResponseDto response = JwtResponseDto.create(jwtResponseDto.access_token());
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(
                HttpStatus.OK,
                response);
    }

    @Operation(summary = "Get the public salt of a user",
            description = "Returns the public salt associated with the given email, used to derive the client-side password hash.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Salt found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = SaltResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/salt/{email}")
    public ResponseEntity<SaltResponseDto> getSalt(
            @Parameter(description = "Email of the user") @PathVariable String email) {
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(HttpStatus.OK, this.authService.saltByEmail(email));
    }

}