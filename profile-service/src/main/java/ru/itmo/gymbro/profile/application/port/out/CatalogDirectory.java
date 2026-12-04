package ru.itmo.gymbro.profile.application.port.out;

public interface CatalogDirectory {

    SportSnapshot getSport(long id);

    GymSnapshot getGym(long id);
}
