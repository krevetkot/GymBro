package ru.itmo.gymbro.catalog.adapter.in.web;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.in.CatalogDirectory;
import ru.itmo.gymbro.catalog.application.port.in.GymSnapshot;
import ru.itmo.gymbro.catalog.application.port.in.SportSnapshot;

@Hidden
@RestController
@RequestMapping("/internal/v1/catalog")
@RequiredArgsConstructor
class InternalCatalogController {

    private final CatalogDirectory catalog;

    @GetMapping("/sports/{id}")
    Mono<SportSnapshot> getSport(@PathVariable @Positive long id) {
        return catalog.getSport(id);
    }

    @GetMapping("/gyms/{id}")
    Mono<GymSnapshot> getGym(@PathVariable @Positive long id) {
        return catalog.getGym(id);
    }
}
