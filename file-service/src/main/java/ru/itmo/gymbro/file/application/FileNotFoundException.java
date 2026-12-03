package ru.itmo.gymbro.file.application;

public class FileNotFoundException extends RuntimeException {
    public FileNotFoundException() { super("Файл не найден"); }
}
