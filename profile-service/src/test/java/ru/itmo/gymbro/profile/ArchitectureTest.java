package ru.itmo.gymbro.profile;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("ru.itmo.gymbro.profile");

    @Test
    void domainDoesNotDependOnFrameworksOrOuterLayers() {
        noClasses().that().resideInAPackage("..profile.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta..", "org.springframework..",
                        "..profile.application..", "..profile.adapter..", "..profile.config..")
                .check(classes);
    }

    @Test
    void applicationDoesNotDependOnAdapters() {
        noClasses().that().resideInAPackage("..profile.application..")
                .should().dependOnClassesThat().resideInAnyPackage("..profile.adapter..", "..profile.config..")
                .check(classes);
    }
}
