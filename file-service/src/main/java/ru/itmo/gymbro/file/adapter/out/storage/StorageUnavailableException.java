package ru.itmo.gymbro.file.adapter.out.storage;

public class StorageUnavailableException extends RuntimeException {
    public StorageUnavailableException(String message, Throwable cause) { super(message, cause); }
}
