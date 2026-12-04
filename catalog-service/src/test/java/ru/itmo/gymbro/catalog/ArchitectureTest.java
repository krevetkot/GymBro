package ru.itmo.gymbro.catalog;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("ru.itmo.gymbro.catalog");

    @Test
    void domainDoesNotDependOnFrameworksOrOuterLayers() {
        noClasses().that().resideInAPackage("..catalog.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "jakarta..", "org.springframework..",
                        "..catalog.application..", "..catalog.adapter..", "..catalog.config..")
                .check(classes);
    }

    @Test
    void applicationDoesNotDependOnAdapters() {
        noClasses().that().resideInAPackage("..catalog.application..")
                .should().dependOnClassesThat().resideInAnyPackage("..catalog.adapter..", "..catalog.config..")
                .check(classes);
    }
}
