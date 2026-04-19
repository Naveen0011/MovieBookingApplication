package com.example.demo.theatre.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Architecture tests for Theatre module.
 * Ensures module isolation and DTO boundary enforcement.
 */
@DisplayName("Theatre Module Architecture Tests")
class TheatreArchitectureTest {

    private static JavaClasses theatreClasses;

    @BeforeAll
    static void setUp() {
        theatreClasses = new ClassFileImporter()
                .importPackages("com.example.demo.theatre");
    }

    @Test
    @DisplayName("Theatre DTOs should only have dependent classes within theatre module")
    void testDtoIsolation() {
        final ArchRule dtoIsolation = classes()
                .that().resideInAPackage("..theatre.application.dto..")
                .should().onlyHaveDependentClassesThat()
                .resideInAnyPackage("com.example.demo.theatre..")
                .because("Theatre DTOs should be isolated to theatre module");

        dtoIsolation.check(theatreClasses);
    }

    @Test
    @DisplayName("Theatre domain should not depend on Booking or Show modules")
    void testNoCrossDependency() {
        final ArchRule noCrossDependency = noClasses()
                .that().resideInAPackage("..theatre.domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "com.example.demo.booking..",
                        "com.example.demo.show.."
                )
                .because("Theatre domain should be independent");

        noCrossDependency.check(theatreClasses);
    }

    @Test
    @DisplayName("Repository interfaces should only be in domain package")
    void testRepositoryLocation() {
        final ArchRule repositoryLocation = classes()
                .that().haveNameMatching(".*Repository")
                .and().areInterfaces()
                .and().resideOutsideOfPackage("..infrastructure.persistence..")
                .should().resideInAPackage("com.example.demo.theatre.domain")
                .because("Repositories are domain abstractions");

        repositoryLocation.check(theatreClasses);
    }
}
