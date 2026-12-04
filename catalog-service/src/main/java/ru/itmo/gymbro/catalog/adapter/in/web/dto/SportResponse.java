package ru.itmo.gymbro.catalog.adapter.in.web.dto;

import ru.itmo.gymbro.catalog.domain.Sport;

public record SportResponse(long id, String name) {

    public static SportResponse from(Sport entity) {
        return new SportResponse(entity.getId(), entity.getName());
    }
}

