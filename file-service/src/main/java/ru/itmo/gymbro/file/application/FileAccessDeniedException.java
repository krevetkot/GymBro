package ru.itmo.gymbro.file.application;

public class FileAccessDeniedException extends RuntimeException {
    public FileAccessDeniedException() { super("Нет доступа к файлу"); }
}
