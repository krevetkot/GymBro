package ru.itmo.gymbro.catalog.adapter.in.web.dto;

import ru.itmo.gymbro.catalog.domain.Gym;

public record GymResponse(long id, String name, String city, String address) {

    public static GymResponse from(Gym entity) {
        return new GymResponse(entity.getId(), entity.getName(), entity.getCity(), entity.getAddress());
    }
}

