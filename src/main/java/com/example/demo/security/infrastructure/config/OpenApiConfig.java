package com.example.demo.security.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures Swagger/OpenAPI with a global Bearer token "Authorize" button,
 * grouped tags, and rich API metadata for the Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "Bearer Authentication";

        return new OpenAPI()
                .info(new Info()
                        .title("🎬 Movie Ticket Booking API")
                        .description("""
                                Online movie ticket booking platform built with **Spring Boot 4** and **Hexagonal Architecture**.

                                ## Features
                                - 🎟️ **Booking** — Reserve seats, bulk book, cancel bookings
                                - 🎬 **Shows** — Browse shows by movie, city, and date
                                - 🏛️ **Theatres** — Theatre and seat management (B2B)
                                - 🎥 **Movies** — Movie catalog CRUD
                                - 👤 **Customers** — Customer profile management
                                - 🔐 **Auth** — JWT authentication with role-based access

                                ## Authentication
                                1. Register or login via `/api/auth/register` or `/api/auth/login`
                                2. Copy the JWT token from the response
                                3. Click the **Authorize** 🔒 button above
                                4. Enter the token (without 'Bearer ' prefix)
                                5. All subsequent requests will include the token automatically

                                ## Roles
                                | Role | Access |
                                |------|--------|
                                | `USER` | Browse movies, shows, book tickets |
                                | `ADMIN` | Full access — create movies, theatres, shows |
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Movie Booking Team")
                                .email("support@moviebooking.example.com"))
                        .license(new License()
                                .name("Demo / Learning")
                                .url("https://github.com/example/movie-booking")))
                .externalDocs(new ExternalDocumentation()
                        .description("📖 Full Documentation (README)")
                        .url("https://github.com/example/movie-booking#readme"))
                .tags(List.of(
                        new Tag().name("🔐 Authentication")
                                .description("Register, login, and get current user info. Public endpoints — no JWT required for register/login."),
                        new Tag().name("🎟️ Bookings")
                                .description("Reserve seats, view bookings, cancel bookings, and bulk operations. Requires authentication."),
                        new Tag().name("🎬 Shows")
                                .description("Browse shows by movie/city/date, view seat availability, and manage shows (ADMIN). Requires authentication."),
                        new Tag().name("🏛️ Theatres")
                                .description("List and manage theatres. GET = USER/ADMIN, CREATE/DELETE = ADMIN only."),
                        new Tag().name("💺 Seats")
                                .description("View and create seats for theatres. Create requires ADMIN role."),
                        new Tag().name("🎥 Movies")
                                .description("Movie catalog — browse all movies or manage them (ADMIN)."),
                        new Tag().name("👤 Customers")
                                .description("Customer profile management. ADMIN only."),
                        new Tag().name("❤️ Health")
                                .description("Application health check endpoint.")
                ))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token (without 'Bearer ' prefix)")));
    }
}
