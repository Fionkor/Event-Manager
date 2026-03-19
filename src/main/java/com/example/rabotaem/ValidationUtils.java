package com.example.rabotaem;

import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^.{4,50}$");
    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]?[0-9]|2[0-3]):[0-5][0-9]$");

    public static void validateUsername(String username) throws AppException {
        if (username == null || username.trim().isEmpty()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Ім'я користувача не може бути порожнім");
        }

        String trimmedUsername = username.trim();

        if (!USERNAME_PATTERN.matcher(trimmedUsername).matches()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Ім'я користувача має містити 3-20 символів (тільки літери a-z, A-Z, цифри 0-9 та підкреслення _)");
        }
    }

    public static void validatePassword(String password) throws AppException {
        if (password == null || password.trim().isEmpty()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Пароль не може бути порожнім");
        }

        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Пароль має містити від 4 до 50 символів");
        }
    }

    public static void validateEventName(String name) throws AppException {
        if (name == null || name.trim().isEmpty()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Назва події не може бути порожньою");
        }

        String trimmedName = name.trim();

        if (trimmedName.length() < 2) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Назва події має містити мінімум 2 символи");
        }

        if (trimmedName.length() > 100) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Назва події не може перевищувати 100 символів");
        }
    }

    public static void validateEventPrice(int price) throws AppException {
        if (price < 0) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Ціна події не може бути від'ємною");
        }

        if (price > 1000000) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Ціна події не може перевищувати 1,000,000");
        }
    }

    public static void validateEventType(String type) throws AppException {
        if (type == null || type.trim().isEmpty()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Тип події не може бути порожнім");
        }

        String upperType = type.toUpperCase().trim();

        if (!upperType.equals("СТЕНДАП") && !upperType.equals("ТЕАТР") &&
                !upperType.equals("КІНО") && !upperType.equals("КОНЦЕРТ")) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Невідомий тип події: " + type + ". Допустимі типи: СТЕНДАП, ТЕАТР, КІНО, КОНЦЕРТ");
        }
    }

    public static void validateEventTime(String time) throws AppException {
        if (time == null || time.trim().isEmpty()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Час події не може бути порожнім");
        }

        String trimmedTime = time.trim();

        if (!TIME_PATTERN.matcher(trimmedTime).matches()) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Невірний формат часу. Використовуйте формат ГГ:ХХ (наприклад, 14:30)");
        }
    }

    public static String sanitizeString(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("\\s+", " ");
    }
}