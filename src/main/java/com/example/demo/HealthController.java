package com.example.demo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "❤️ Health")
public class HealthController {

    @Operation(
            summary = "Health check",
            description = "Returns application health status. Public endpoint — no authentication required.",
            security = {}
    )
    @ApiResponse(responseCode = "200", description = "Application is healthy")
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "application", "Movie Ticket Booking",
                "message", "Application is running successfully!"
        );
    }
}
