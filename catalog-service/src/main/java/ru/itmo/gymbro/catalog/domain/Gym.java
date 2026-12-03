package ru.itmo.gymbro.catalog.domain;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class Gym {

    @ToString.Include
    private Long id;

    @ToString.Include
    private String name;

    @EqualsAndHashCode.Include
    @ToString.Include
    private String city;

    @EqualsAndHashCode.Include
    @ToString.Include
    private String address;

    public Gym(Long id, String name, String city, String address) {
        this.id = id;
        this.name = checkText(name, "Название зала обязательно");
        this.city = checkText(city, "Город обязателен");
        this.address = checkText(address, "Адрес обязателен");
    }

    public static Gym of(String name, String city, String address) {
        return new Gym(null, name, city, address);
    }

    public void relocate(String newCity, String newAddress) {
        this.city = checkText(newCity, "Город обязателен");
        this.address = checkText(newAddress, "Адрес обязателен");
    }

    public void rename(String newName) {
        this.name = checkText(newName, "Название зала обязательно");
    }

    private static String checkText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
