package ru.itmo.gymbro.profile;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("ru.itmo.gymbro.profile");

    @Test
    void domainHasNoFrameworkOrPersistenceDependencies() {
        noClasses().that().resideInAPackage("..profile.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta..", "org.springframework..", "..profile.repository..", "..profile.adapter..")
                .check(classes);
    }

    @Test
    void useCasesDependOnPortsRatherThanJpa() {
        noClasses().that().resideInAPackage("..profile.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..profile.repository..", "..profile.model..", "..profile.adapter..")
                .check(classes);
    }
}
