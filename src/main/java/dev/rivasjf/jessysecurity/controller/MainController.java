package dev.rivasjf.jessysecurity.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;

@Tag(name = "Main", description = "Endpoints públicos de estado del servicio")
@RestController
public class MainController {

    @Operation(summary = "Health check",
            description = "Returns a simple greeting to confirm the service is up.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Service is up",
                    content = @Content(mediaType = "text/plain", schema = @Schema(example = "Hello, World!")))
    })
    @GetMapping("/")
    public String home() {
        return "Hello, World!";
    }

    @Operation(summary = "Current server time",
            description = "Returns the current UTC timestamp of the server in ISO-8601 format.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Server time",
                    content = @Content(mediaType = "text/plain", schema = @Schema(example = "2026-09-13T20:30:00.123456Z")))
    })
    @GetMapping("/now")
    public String now() {
        return Instant.now().toString();
    }
}
