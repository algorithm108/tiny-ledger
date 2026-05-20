package com.homework.ledger.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@DisplayName("Architecture Tests")
class ArchitectureTest {

    private static final String BASE_PACKAGE = "com.homework.ledger";
    
    private static JavaClasses importedClasses;

    @BeforeAll
    static void setup() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE_PACKAGE);
    }

    @Test
    @DisplayName("Controllers should only depend on services, not on other controllers")
    void controllers_should_not_depend_on_other_controllers() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..controller..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().dependOnClassesThat()
                .resideInAPackage("..controller..")
                .allowEmptyShould(true)
                .because("Controllers should not depend on other controllers");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Services should not depend on controllers")
    void services_should_not_depend_on_controllers() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..service..")
                .should().dependOnClassesThat()
                .resideInAPackage("..controller..")
                .allowEmptyShould(true)
                .because("Services should not know about controllers");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Controllers should be annotated with @RestController")
    void controllers_should_be_annotated_with_rest_controller() {
        ArchRule rule = classes()
                .that().resideInAPackage("..controller..")
                .and().haveSimpleNameEndingWith("Controller")
                .should().beAnnotatedWith(org.springframework.web.bind.annotation.RestController.class)
                .allowEmptyShould(true)
                .because("Controllers should be Spring REST controllers");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Services should be annotated with @Service")
    void services_should_be_annotated_with_service() {
        ArchRule rule = classes()
                .that().resideInAPackage("..service..")
                .and().haveSimpleNameEndingWith("Service")
                .should().beAnnotatedWith(org.springframework.stereotype.Service.class)
                .allowEmptyShould(true)
                .because("Services should be Spring managed beans");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("DTOs should be records")
    void dtos_should_be_records() {
        ArchRule rule = classes()
                .that().resideInAPackage("..dto..")
                .should().beRecords()
                .allowEmptyShould(true)
                .because("DTOs should be simple data carriers (records)");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Models should be records")
    void models_should_be_records() {
        ArchRule rule = classes()
                .that().resideInAPackage("..model..")
                .and().areNotEnums()
                .should().beRecords()
                .allowEmptyShould(true)
                .because("Domain models should be immutable records");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("Exceptions should extend RuntimeException")
    void exceptions_should_extend_runtime_exception() {
        ArchRule rule = classes()
                .that().resideInAPackage("..exception..")
                .and().haveSimpleNameEndingWith("Exception")
                .should().beAssignableTo(RuntimeException.class)
                .allowEmptyShould(true)
                .because("We use unchecked exceptions for cleaner code");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("No classes should use java.util.logging")
    void no_java_util_logging() {
        ArchRule rule = noClasses()
                .should().dependOnClassesThat()
                .resideInAPackage("java.util.logging..")
                .allowEmptyShould(true)
                .because("We should use SLF4J for logging if needed");

        rule.check(importedClasses);
    }

    @Test
    @DisplayName("No classes should use System.out or System.err")
    void no_system_out_or_err() {
        ArchRule rule = noClasses()
                .should().accessClassesThat()
                .haveFullyQualifiedName("java.io.PrintStream")
                .allowEmptyShould(true)
                .because("Use proper logging instead of System.out/err");

        rule.check(importedClasses);
    }
}

