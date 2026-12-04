package ru.itmo.gymbro.events;

public final class Topics {

    public static final String USER_EVENTS = "user-events";
    public static final String CATALOG_EVENTS = "catalog-events";
    public static final String CERTIFICATE_EVENTS = "certificate-events";
    public static final String MATCH_EVENTS = "match-events";
    public static final String GYM_REQUEST_EVENTS = "gym-request-events";
    public static final String FILE_EVENTS = "file-events";

    public static final String DEAD_LETTER_SUFFIX = ".DLT";

    private Topics() {
    }
}
