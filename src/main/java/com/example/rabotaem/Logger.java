package com.example.rabotaem;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Logger {
    private static final String LOG_FILE = "app.log";
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public enum LogLevel {
        INFO, WARNING, ERROR, DEBUG
    }

    public static void log(LogLevel level, String message) {
        String timestamp = dateFormat.format(new Date());
        String logMessage = String.format("[%s] [%s] %s", timestamp, level, message);

        // Вивід у консоль
        System.out.println(getColoredMessage(level, logMessage));

        // Запис у файл
        writeToFile(logMessage);
    }

    public static void logInfo(String message) {
        log(LogLevel.INFO, message);
    }

    public static void logWarning(String message) {
        log(LogLevel.WARNING, message);
    }

    public static void logError(String message) {
        log(LogLevel.ERROR, message);
    }

    public static void logError(String message, Exception e) {
        log(LogLevel.ERROR, message + " | Помилка: " + e.getMessage());
    }

    public static void logDebug(String message) {
        log(LogLevel.DEBUG, message);
    }

    private static void writeToFile(String message) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(message);
        } catch (IOException e) {
            System.err.println("Помилка запису в лог-файл: " + e.getMessage());
        }
    }

    private static String getColoredMessage(LogLevel level, String message) {
        switch (level) {
            case INFO: return "ℹ️ " + message;
            case WARNING: return "⚠️ " + message;
            case ERROR: return "❌ " + message;
            case DEBUG: return "🐛 " + message;
            default: return message;
        }
    }

    public static void clearLogFile() {
        try {
            new FileWriter(LOG_FILE, false).close();
            logInfo("Лог-файл очищено");
        } catch (IOException e) {
            System.err.println("Помилка очищення лог-файлу: " + e.getMessage());
        }
    }
}