package ru.itmo.gymbro.profile.application.port.in;

import ru.itmo.gymbro.profile.domain.UserProfile;
import ru.itmo.gymbro.profile.domain.UserSport;

import java.time.LocalDate;
import java.util.List;

public interface ProfileUseCases {

    public UserProfile getByUserId(long userId);

    public SavedProfile saveMine(String name, LocalDate birthDate, String about);

    public UserProfile replaceMySports(List<UserSport> sports);

    public UserProfile replaceMyGyms(List<Long> gymIds);

    public UserProfile changeMyHourlyRate(Integer hourlyRate);

    public boolean isVerifiedTrainer(long userId);
}
