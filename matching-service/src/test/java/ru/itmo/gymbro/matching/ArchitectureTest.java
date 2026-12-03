package ru.itmo.gymbro.matching;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("ru.itmo.gymbro.matching");

    @Test
    void domainHasNoFrameworkOrPersistenceDependencies() {
        noClasses().that().resideInAPackage("..matching.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta..", "org.springframework..", "..matching.adapter..")
                .check(classes);
    }

    @Test
    void useCasesDependOnPortsRatherThanJpa() {
        noClasses().that().resideInAPackage("..matching.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..matching.adapter..")
                .check(classes);
    }
}
