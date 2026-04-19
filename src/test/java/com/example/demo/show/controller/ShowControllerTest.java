package com.example.demo.show.controller;

import com.example.demo.show.application.ShowService;
import com.example.demo.show.application.dto.ShowDto;
import com.example.demo.show.application.dto.ShowSearchResult;
import com.example.demo.show.domain.ShowTime;
import com.example.demo.show.presentation.ShowController;
import com.example.demo.security.application.AppUserDetailsService;
import com.example.demo.security.application.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * MVC tests for ShowController.
 * Tests show endpoints and seat availability retrieval.
 */
@WebMvcTest(ShowController.class)
@DisplayName("Show Controller MVC Tests")
@WithMockUser(roles = "USER")
class ShowControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ShowService showService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private AppUserDetailsService appUserDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("GET /api/shows/{id} should return show details")
    void testGetShow() throws Exception {
        // Arrange
        final Long showId = 1L;
        final ShowDto mockResponse = new ShowDto(showId, 1L, 1L, LocalDate.now().plusDays(5),
                ShowTime.EVENING, 150, 10, 140, new BigDecimal("300.00"), true);

        when(showService.getShowById(showId)).thenReturn(mockResponse);

        // Act & Assert
        mockMvc.perform(get("/api/shows/{id}", showId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(showId))
                .andExpect(jsonPath("$.availableSeats").value(140));
    }

    @Test
    @DisplayName("GET /api/shows/{id}/seats/available should return available seats")
    void testGetAvailableSeats() throws Exception {
        // Arrange
        final Long showId = 1L;
        when(showService.getAvailableSeats(showId)).thenReturn(new java.util.ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/shows/{id}/seats/available", showId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/shows/browse should filter shows by movie, city, date")
    void testBrowseShows() throws Exception {
        // Arrange
        final Long movieId = 1L;
        final String city = "Mumbai";
        final LocalDate date = LocalDate.now().plusDays(5);

        final List<ShowSearchResult> mockResults = List.of(
                new ShowSearchResult(1L, "Inception", "English", "Sci-Fi", "PVR", "Mumbai",
                        "123 Main", date, ShowTime.EVENING, "17:00", 140,
                        new BigDecimal("300.00"), new BigDecimal("240.00"), "20% Afternoon")
        );

        when(showService.browseShows(movieId, city, date)).thenReturn(mockResults);

        // Act & Assert
        mockMvc.perform(get("/api/shows/browse")
                        .param("movieId", movieId.toString())
                        .param("city", city)
                        .param("date", date.toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].movieTitle").value("Inception"))
                .andExpect(jsonPath("$[0].availableSeats").value(140));
    }
}

