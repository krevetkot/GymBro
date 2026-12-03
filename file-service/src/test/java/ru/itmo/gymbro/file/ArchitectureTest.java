package ru.itmo.gymbro.file;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("ru.itmo.gymbro.file");

    @Test
    void domainDoesNotDependOnFrameworksOrAdapters() {
        noClasses().that().resideInAPackage("..file.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "jakarta..", "..file.adapter..")
                .check(classes);
    }

    @Test
    void applicationDoesNotDependOnAdapters() {
        noClasses().that().resideInAPackage("..file.application..")
                .should().dependOnClassesThat().resideInAPackage("..file.adapter..")
                .check(classes);
    }
}
