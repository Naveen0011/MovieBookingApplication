package com.example.demo.theatre.repository;

import com.example.demo.theatre.domain.Theatre;
import com.example.demo.theatre.domain.TheatreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Repository Integration Tests for Theatre.
 * Uses H2 in-memory database for fast integration testing.
 */
@DataJpaTest
@ActiveProfiles("test")
@ComponentScan(basePackages = "com.example.demo.theatre.infrastructure.persistence")
@DisplayName("Theatre Repository Integration Tests")
class TheatreRepositoryIntegrationTest {

    @Autowired
    private TheatreRepository theatreRepository;

    private Theatre testTheatre;

    @BeforeEach
    void setUp() {
        testTheatre = new Theatre(
                null,
                "PVR Mumbai",
                "Mumbai",
                "123 Main Street, Mumbai 400001",
                500,  // totalCapacity
                "pvr.mumbai@example.com",
                true
        );
    }

    @Test
    @DisplayName("Should save theatre to H2 database")
    void testSaveTheatre() {
        // Arrange
        assertNull(testTheatre.getId(), "Theatre should not have ID before save");

        // Act
        final Theatre savedTheatre = theatreRepository.save(testTheatre);

        // Assert
        assertNotNull(savedTheatre.getId(), "Theatre should have ID after save");
        assertEquals("PVR Mumbai", savedTheatre.getName());
        assertEquals("Mumbai", savedTheatre.getCity());
        assertEquals(500, savedTheatre.getTotalCapacity());
        assertTrue(savedTheatre.isActive());
        System.out.println("✓ Theatre saved successfully with ID: " + savedTheatre.getId());
    }

    @Test
    @DisplayName("Should retrieve theatre by ID from H2 database")
    void testFindTheatreById() {
        // Arrange
        final Theatre savedTheatre = theatreRepository.save(testTheatre);
        final Long theatreId = savedTheatre.getId();

        // Act
        final Optional<Theatre> retrievedTheatre = theatreRepository.findById(theatreId);

        // Assert
        assertTrue(retrievedTheatre.isPresent(), "Theatre should be found in database");
        assertEquals(theatreId, retrievedTheatre.get().getId());
        assertEquals("PVR Mumbai", retrievedTheatre.get().getName());
        System.out.println("✓ Theatre retrieved from database with ID: " + theatreId);
    }

    @Test
    @DisplayName("Should find theatres by city from H2 database")
    void testFindTheatresByCity() {
        // Arrange
        final String city = "Mumbai";
        final Theatre theatre1 = new Theatre(null, "PVR Mumbai", city, "123 Main St", 500,
                "pvr@example.com", true);
        final Theatre theatre2 = new Theatre(null, "INOX Mumbai", city, "456 Park Ave", 450,
                "inox@example.com", true);
        final Theatre theatre3 = new Theatre(null, "PVR Delhi", "Delhi", "789 Central St", 600,
                "pvr.delhi@example.com", true);

        theatreRepository.save(theatre1);
        theatreRepository.save(theatre2);
        theatreRepository.save(theatre3);

        // Act
        final List<Theatre> mumbaiTheatres = theatreRepository.findByCity(city);

        // Assert
        assertEquals(2, mumbaiTheatres.size(), "Should find 2 theatres in Mumbai");
        assertTrue(mumbaiTheatres.stream().allMatch(t -> t.getCity().equals(city)));
        System.out.println("✓ Retrieved " + mumbaiTheatres.size() + " theatres in " + city);
    }

    @Test
    @DisplayName("Should update theatre information in H2 database")
    void testUpdateTheatreInformation() {
        // Arrange
        final Theatre savedTheatre = theatreRepository.save(testTheatre);
        savedTheatre.setName("PVR Mumbai Premium");
        savedTheatre.setTotalCapacity(600);

        // Act
        final Theatre updatedTheatre = theatreRepository.save(savedTheatre);

        // Assert
        assertEquals("PVR Mumbai Premium", updatedTheatre.getName());
        assertEquals(600, updatedTheatre.getTotalCapacity());
        System.out.println("✓ Theatre updated: name=" + updatedTheatre.getName() +
                ", capacity=" + updatedTheatre.getTotalCapacity());
    }

    @Test
    @DisplayName("Should deactivate theatre in H2 database")
    void testDeactivateTheatre() {
        // Arrange
        final Theatre savedTheatre = theatreRepository.save(testTheatre);
        savedTheatre.setActive(false);

        // Act
        final Theatre deactivatedTheatre = theatreRepository.save(savedTheatre);

        // Assert
        assertFalse(deactivatedTheatre.isActive());
        System.out.println("✓ Theatre deactivated successfully");
    }

    @Test
    @DisplayName("Should retrieve all theatres from H2 database")
    void testFindAllTheatres() {
        // Arrange
        theatreRepository.save(testTheatre);
        theatreRepository.save(new Theatre(null, "INOX Mumbai", "Mumbai", "456 Park Ave", 450,
                "inox@example.com", true));
        theatreRepository.save(new Theatre(null, "PVR Delhi", "Delhi", "789 Central St", 600,
                "pvr.delhi@example.com", true));

        // Act
        final List<Theatre> allTheatres = theatreRepository.findAll();

        // Assert
        assertTrue(allTheatres.size() >= 3, "Should have at least 3 theatres");
        System.out.println("✓ Retrieved " + allTheatres.size() + " theatres from database");
    }

    @Test
    @DisplayName("Should verify theatre persistence across multiple operations")
    void testTheatrePersistence() {
        // Act & Assert - Save
        final Theatre savedTheatre = theatreRepository.save(testTheatre);
        assertNotNull(savedTheatre.getId());
        final Long theatreId = savedTheatre.getId();
        System.out.println("✓ Step 1: Theatre saved with ID: " + theatreId);

        // Act & Assert - Retrieve
        final Optional<Theatre> retrieved1 = theatreRepository.findById(theatreId);
        assertTrue(retrieved1.isPresent());
        System.out.println("✓ Step 2: Theatre retrieved successfully");

        // Act & Assert - Update
        retrieved1.get().setTotalCapacity(700);
        theatreRepository.save(retrieved1.get());
        System.out.println("✓ Step 3: Theatre capacity updated to 700");

        // Act & Assert - Verify Update
        final Optional<Theatre> retrieved2 = theatreRepository.findById(theatreId);
        assertTrue(retrieved2.isPresent());
        assertEquals(700, retrieved2.get().getTotalCapacity());
        System.out.println("✓ Step 4: Updated capacity verified: " + retrieved2.get().getTotalCapacity());
    }
}

