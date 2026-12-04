package ru.itmo.gymbro.matching.application.port.out;

import java.util.List;

public record ProfileSnapshot(long userId, String name, int age, String about,
                              List<Long> sportIds, List<Long> gymIds, TrainerSnapshot trainer) {

    public ProfileSnapshot {
        sportIds = List.copyOf(sportIds);
        gymIds = List.copyOf(gymIds);
    }

    public ProfileSnapshot(long userId, String name, int age, String about, List<Long> sportIds, List<Long> gymIds) {
        this(userId, name, age, about, sportIds, gymIds, null);
    }

    public record TrainerSnapshot(Integer hourlyRate) {
    }
}
