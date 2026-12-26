package org.ezhik.authTG.util;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/** Formats the timestamp when an authentication message is created. */
public final class LoginTimeFormatter {
    private final DateTimeFormatter dateTime;
    private final DateTimeFormatter date;
    private final DateTimeFormatter time;

    public LoginTimeFormatter(String zone, String dateTimePattern, String datePattern,
                              String timePattern, Consumer<String> warning) {
        ZoneId zoneId;
        try {
            zoneId = "system".equalsIgnoreCase(zone) ? ZoneId.systemDefault() : ZoneId.of(zone);
        } catch (DateTimeException e) {
            warning.accept("Invalid login-time.timezone; using the server timezone.");
            zoneId = ZoneId.systemDefault();
        }
        dateTime = formatter(dateTimePattern, "dd.MM.yyyy HH:mm:ss", "datetime-format", zoneId, warning);
        date = formatter(datePattern, "dd.MM.yyyy", "date-format", zoneId, warning);
        time = formatter(timePattern, "HH:mm:ss", "time-format", zoneId, warning);
    }

    private static DateTimeFormatter formatter(String pattern, String fallback, String key,
                                               ZoneId zone, Consumer<String> warning) {
        try {
            if (pattern.isBlank()) {
                throw new IllegalArgumentException("Empty pattern");
            }
            DateTimeFormatter result = DateTimeFormatter.ofPattern(pattern, Locale.ROOT).withZone(zone);
            result.format(Instant.EPOCH);
            return result;
        } catch (IllegalArgumentException | DateTimeException e) {
            warning.accept("Invalid login-time." + key + "; using " + fallback + ".");
            return DateTimeFormatter.ofPattern(fallback, Locale.ROOT).withZone(zone);
        }
    }

    public String replace(String message, Instant timestamp) {
        if (!message.contains("{LOGIN_")) {
            return message;
        }
        return message.replace("{LOGIN_DATETIME}", dateTime.format(timestamp))
                .replace("{LOGIN_DATE}", date.format(timestamp))
                .replace("{LOGIN_TIME}", time.format(timestamp));
    }
}
