package com.example.rag.utils;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Utility class for handling LocalDateTime operations.
 */
@AllArgsConstructor
public class LocalDateTimeUtil {

    private static final String KOLKATA_TIMEZONE = "Asia/Kolkata";
    private static final ZoneId KOLKATA_ZONE = ZoneId.of(KOLKATA_TIMEZONE);


    /**
     * Gets the current date and time in Asia/Kolkata timezone.
     *
     * @return current LocalDateTime in Asia/Kolkata timezone
     */
    public static LocalDateTime getCurrentDateTimeInKolkata() {
        return LocalDateTime.now(KOLKATA_ZONE);
    }
    /**
     * Converts epoch seconds to LocalDateTime in Asia/Kolkata timezone.
     *
     * @param epoc epoch seconds
     * @return LocalDateTime in Asia/Kolkata timezone
     */
    public static LocalDateTime epocToLocalDateTime(Long epoc) {
        if (epoc == null) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(epoc), KOLKATA_ZONE);
    }
}
