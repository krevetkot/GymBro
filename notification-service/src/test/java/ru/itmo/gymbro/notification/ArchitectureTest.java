package ru.itmo.gymbro.notification;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

class ArchitectureTest {
    private final JavaClasses classes = new ClassFileImporter()
            .importPackages("ru.itmo.gymbro.notification");

    @Test
    void domainDoesNotDependOnFrameworksOrAdapters() {
        noClasses().that().resideInAPackage("..notification.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..", "jakarta..", "..notification.adapter..")
                .check(classes);
    }

    @Test
    void applicationDoesNotDependOnAdapters() {
        noClasses().that().resideInAPackage("..notification.application..")
                .should().dependOnClassesThat().resideInAPackage("..notification.adapter..")
                .check(classes);
    }
}
