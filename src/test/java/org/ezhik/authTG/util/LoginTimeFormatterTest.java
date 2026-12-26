package org.ezhik.authTG.util;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Standalone regression test; run with java after compiling with javac. */
public final class LoginTimeFormatterTest {
    public static void main(String[] args) {
        List<String> warnings = new ArrayList<>();
        Instant instant = Instant.parse("2026-12-26T23:04:05Z");
        LoginTimeFormatter formatter = new LoginTimeFormatter("Europe/Moscow",
                "dd/MM/yyyy HH:mm:ss", "yyyy-MM-dd", "HH:mm", warnings::add);
        equal("27/12/2026 02:04:05|2026-12-27|02:04", formatter.replace(
                "{LOGIN_DATETIME}|{LOGIN_DATE}|{LOGIN_TIME}", instant));
        equal("<gold>02:04</gold> `02:04` {TIME} {IP}", formatter.replace(
                "<gold>{LOGIN_TIME}</gold> `{LOGIN_TIME}` {TIME} {IP}", instant));
        equal("unchanged", formatter.replace("unchanged", instant));
        equal("", formatter.replace("", instant));
        equal(0, warnings.size());

        formatter = new LoginTimeFormatter("UTC", "invalid[", "", "nonsense", warnings::add);
        equal("26.12.2026 23:04:05|26.12.2026|23:04:05", formatter.replace(
                "{LOGIN_DATETIME}|{LOGIN_DATE}|{LOGIN_TIME}", instant));
        equal(3, warnings.size());
        new LoginTimeFormatter("invalid/timezone", "dd.MM.yyyy", "dd.MM.yyyy", "HH:mm", warnings::add);
        equal(4, warnings.size());
        System.out.println("LoginTimeFormatter checks passed");
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected: " + expected + "; actual: " + actual);
        }
    }
}
