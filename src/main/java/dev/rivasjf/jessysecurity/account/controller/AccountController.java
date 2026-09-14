package dev.rivasjf.jessysecurity.account.controller;

import dev.rivasjf.jessysecurity.account.dto.request.AccountRegisterRequestDto;
import dev.rivasjf.jessysecurity.account.dto.request.AccountUpdateRequestDto;
import dev.rivasjf.jessysecurity.account.dto.response.AccountListResponseDto;
import dev.rivasjf.jessysecurity.account.dto.response.AccountResponseDto;
import dev.rivasjf.jessysecurity.account.service.AccountService;
import dev.rivasjf.jessysecurity.common.Dto.ApiErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Accounts", description = "Gestión de cuentas del usuario autenticado")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController (AccountService accountService) {
        this.accountService = accountService;
    }

    @Operation(summary = "Register a new account",
            description = "Creates a new account for the authenticated user and returns the created account.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Account created successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<AccountResponseDto> registerAccount(
            @Valid @RequestBody AccountRegisterRequestDto requestDto,
            @AuthenticationPrincipal UserDetails userDetails) {
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(HttpStatus.CREATED, this.accountService.registerAccount(userDetails.getUsername(), requestDto));
    }

    @Operation(summary = "List the accounts of the authenticated user",
            description = "Returns a summary of all accounts belonging to the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Accounts found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountListResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/list")
    public ResponseEntity<List<AccountListResponseDto>> getUserAccounts(@AuthenticationPrincipal UserDetails userDetails) {
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(HttpStatus.OK, this.accountService.getUserAccounts(userDetails.getUsername()));
    }

    @Operation(summary = "Get an account by id",
            description = "Returns the account with the given id if it belongs to the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User or account not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> getAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(description = "Id of the account to retrieve", required = true)
            @PathVariable String id) {
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(HttpStatus.OK, this.accountService.getAccount(userDetails.getUsername(), id));
    }

    @Operation(summary = "Update an account",
            description = "Updates the fields provided in the request body for the account of the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Account updated successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AccountResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request data",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User or account not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/update")
    public ResponseEntity<AccountResponseDto> updateAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AccountUpdateRequestDto requestDto) {
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(HttpStatus.OK, this.accountService.updateAccount(userDetails.getUsername(), requestDto));
    }

    @Operation(summary = "Delete an account",
            description = "Deletes the account with the given id if it belongs to the authenticated user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Account deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid account id",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User or account not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(description = "Id of the account to delete", required = true)
            @PathVariable String id) {
        this.accountService.deleteAccount(userDetails.getUsername(), id);
        return dev.rivasjf.jessysecurity.common.Dto.ApiResponse.success(HttpStatus.NO_CONTENT, null);
    }
}