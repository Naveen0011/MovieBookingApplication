package com.example.demo.show.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Architecture tests for Show module.
 * Ensures module isolation and DTO boundary enforcement.
 */
@DisplayName("Show Module Architecture Tests")
class ShowArchitectureTest {

    private static JavaClasses showClasses;

    @BeforeAll
    static void setUp() {
        showClasses = new ClassFileImporter()
                .importPackages("com.example.demo.show");
    }

    @Test
    @DisplayName("Show DTOs should only have dependent classes within show module")
    void testDtoIsolation() {
        final ArchRule dtoIsolation = classes()
                .that().resideInAPackage("..show.application.dto..")
                .should().onlyHaveDependentClassesThat()
                .resideInAnyPackage("com.example.demo.show..")
                .because("Show DTOs should be isolated to show module");

        dtoIsolation.check(showClasses);
    }

    @Test
    @DisplayName("Show domain classes should not import Booking classes")
    void testNoBookingDependency() {
        final ArchRule noBookingDependency = noClasses()
                .that().resideInAPackage("..show.domain..")
                .should().dependOnClassesThat()
                .resideInAPackage("com.example.demo.booking..")
                .because("Show domain should not depend on booking module");

        noBookingDependency.check(showClasses);
    }

    @Test
    @DisplayName("ShowSeatRepository should only be in domain package")
    void testRepositoryLocation() {
        final ArchRule repositoryLocation = classes()
                .that().haveNameMatching(".*Repository")
                .and().areInterfaces()
                .and().resideOutsideOfPackage("..infrastructure.persistence..")
                .should().resideInAPackage("com.example.demo.show.domain")
                .because("Repositories are domain abstractions");

        repositoryLocation.check(showClasses);
    }
}
