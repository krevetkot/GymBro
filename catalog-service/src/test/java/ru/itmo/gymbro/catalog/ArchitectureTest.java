package ru.itmo.gymbro.catalog;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("ru.itmo.gymbro.catalog");

    @Test
    void domainHasNoFrameworkOrPersistenceDependencies() {
        noClasses().that().resideInAPackage("..catalog.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta..", "org.springframework..", "..catalog.repository..", "..catalog.adapter..")
                .check(classes);
    }

    @Test
    void useCasesDependOnPortsRatherThanRepositories() {
        noClasses().that().resideInAPackage("..catalog.service..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..catalog.repository..", "..catalog.model..", "..catalog.adapter..")
                .check(classes);
    }
}
