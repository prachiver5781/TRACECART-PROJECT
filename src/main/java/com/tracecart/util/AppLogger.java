package com.tracecart.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Lightweight console logger with timestamps; no external logging library needed. */
public final class AppLogger {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AppLogger() { }

    public static void info(String message) {
        print("INFO", message);
    }

    public static void warning(String message) {
        print("WARNING", message);
    }

    public static void error(String message) {
        print("ERROR", message);
    }

    private static void print(String level, String message) {
        System.out.println("[" + LocalDateTime.now().format(FORMAT) + "] "
                + level + ": " + message);
    }
}
