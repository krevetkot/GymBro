package ru.itmo.gymbro.identity;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("ru.itmo.gymbro.identity");

    @Test
    void domainDoesNotDependOnFrameworksOrOuterLayers() {
        noClasses().that().resideInAPackage("..identity.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta..", "org.springframework..",
                        "..identity.application..", "..identity.adapter..", "..identity.config..")
                .check(classes);
    }

    @Test
    void applicationDoesNotDependOnAdapters() {
        noClasses().that().resideInAPackage("..identity.application..")
                .should().dependOnClassesThat().resideInAnyPackage("..identity.adapter..", "..identity.config..")
                .check(classes);
    }
}
