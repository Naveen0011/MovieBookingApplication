package com.example.demo.booking.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

/**
 * Architecture tests for Booking module.
 * Ensures module isolation and DTO boundary enforcement.
 */
@DisplayName("Booking Module Architecture Tests")
class BookingArchitectureTest {

    private static JavaClasses bookingClasses;

    @BeforeAll
    static void setUp() {
        bookingClasses = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.example.demo.booking");
    }

    @Test
    @DisplayName("Booking DTOs should only have dependent classes within booking module")
    void testDtoIsolation() {
        final ArchRule dtoIsolation = classes()
                .that().resideInAPackage("..booking.application.dto..")
                .should().onlyHaveDependentClassesThat()
                .resideInAnyPackage("com.example.demo.booking..")
                .because("Booking DTOs should be isolated to booking module");

        dtoIsolation.check(bookingClasses);
    }

    @Test
    @DisplayName("Booking domain should not depend on other modules")
    void testNoCrossDependency() {
        final ArchRule noCrossDependency = noClasses()
                .that().resideInAPackage("..booking.domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "com.example.demo.show..",
                        "com.example.demo.theatre..",
                        "com.example.demo.movie..",
                        "com.example.demo.customer.."
                )
                .because("Booking domain should not directly depend on other domain modules");

        noCrossDependency.check(bookingClasses);
    }

    @Test
    @DisplayName("Booking should follow layered architecture")
    void testLayeredArchitecture() {
        final ArchRule layeredArchitecture = onionArchitecture()
                .domainModels("com.example.demo.booking.domain..")
                .applicationServices("com.example.demo.booking.application..")
                .adapter("persistence", "com.example.demo.booking.infrastructure.persistence..")
                .adapter("payment", "com.example.demo.booking.infrastructure.payment..")
                .adapter("web", "com.example.demo.booking.presentation..")
                .withOptionalLayers(true);

        layeredArchitecture.check(bookingClasses);
    }

    @Test
    @DisplayName("Repository interfaces should only be in domain package")
    void testRepositoryLocation() {
        final ArchRule repositoryLocation = classes()
                .that().haveNameMatching(".*Repository")
                .and().areInterfaces()
                .and().resideOutsideOfPackage("..infrastructure.persistence..")
                .should().resideInAPackage("com.example.demo.booking.domain")
                .because("Repositories are domain abstractions");

        repositoryLocation.check(bookingClasses);
    }
}
