package com.example.rabotaem;

import java.io.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class JsonUtils {



    // Збереження подій у JSON-файл
    public static void saveEventsToFile(List<Event> events, String filename) throws AppException {
        try (FileWriter writer = new FileWriter(filename)) {
            String json = serializeEventsToJson(events);
            writer.write(json);
            Logger.logInfo("Події збережено у файл: " + filename + " (подій: " + events.size() + ")");
        } catch (IOException e) {
            Logger.logError("Помилка збереження подій у файл: " + filename, e);
            throw new AppException(AppException.ErrorType.DATABASE_ERROR,
                    "Не вдалося зберегти події у файл: " + e.getMessage());
        }
    }

    // Завантаження подій з JSON-файлу
    public static ArrayList<Event> loadEventsFromFile(String filename) throws AppException {
        try (FileReader reader = new FileReader(filename)) {
            StringBuilder jsonBuilder = new StringBuilder();
            char[] buffer = new char[4096];
            int charsRead;
            while ((charsRead = reader.read(buffer)) != -1) {
                jsonBuilder.append(buffer, 0, charsRead);
            }

            String json = jsonBuilder.toString();
            ArrayList<Event> events = deserializeEventsFromJson(json);
            Logger.logInfo("Події завантажено з файлу: " + filename + " (подій: " + events.size() + ")");
            return events;

        } catch (FileNotFoundException e) {
            Logger.logInfo("Файл подій не знайдено, буде створено новий: " + filename);
            return new ArrayList<>();
        } catch (IOException e) {
            Logger.logError("Помилка завантаження подій з файлу: " + filename, e);
            throw new AppException(AppException.ErrorType.DATABASE_ERROR,
                    "Не вдалося завантажити події з файлу: " + e.getMessage());
        }
    }

    // Збереження користувачів у JSON-файл
    public static void saveUsersToFile(List<User> users, String filename) throws AppException {
        try (FileWriter writer = new FileWriter(filename)) {
            String json = serializeUsersToJson(users);
            writer.write(json);
            Logger.logInfo("Користувачі збережені у файл: " + filename + " (користувачів: " + users.size() + ")");
        } catch (IOException e) {
            Logger.logError("Помилка збереження користувачів у файл: " + filename, e);
            throw new AppException(AppException.ErrorType.DATABASE_ERROR,
                    "Не вдалося зберегти користувачів у файл: " + e.getMessage());
        }
    }

    // Завантаження користувачів з JSON-файлу
    public static ArrayList<User> loadUsersFromFile(String filename) throws AppException {
        try (FileReader reader = new FileReader(filename)) {
            StringBuilder jsonBuilder = new StringBuilder();
            char[] buffer = new char[4096];
            int charsRead;
            while ((charsRead = reader.read(buffer)) != -1) {
                jsonBuilder.append(buffer, 0, charsRead);
            }

            String json = jsonBuilder.toString();
            ArrayList<User> users = deserializeUsersFromJson(json);
            Logger.logInfo("Користувачі завантажені з файлу: " + filename + " (користувачів: " + users.size() + ")");
            return users;

        } catch (FileNotFoundException e) {
            Logger.logInfo("Файл користувачів не знайдено, буде створено новий: " + filename);
            return new ArrayList<>();
        } catch (IOException e) {
            Logger.logError("Помилка завантаження користувачів з файлу: " + filename, e);
            throw new AppException(AppException.ErrorType.DATABASE_ERROR,
                    "Не вдалося завантажити користувачів з файлу: " + e.getMessage());
        }
    }

    // Експорт подій у простий текстовий файл (як у твоєму DataManager)
    public static void exportEventsToFile(List<Event> events, String filename) throws AppException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Event event : events) {
                writer.write("Назва: " + event.getNameOfEvent() + "\n");
                writer.write("Опис: " + event.getInfoOfEvent() + "\n");
                writer.write("Час: " + event.getTimeOfEvent() + "\n");
                writer.write("Ціна: " + event.getPriceOfEvent() + "\n");
                writer.write("Тип: " + event.getTypeOfEvent() + "\n");
                writer.write("Створювач: " + event.getOwnerUsername() + "\n");
                writer.write("ID: " + event.getEventId() + "\n");
                writer.write("-".repeat(50) + "\n\n");
            }
            Logger.logInfo("Події експортовано у файл: " + filename);
        } catch (IOException e) {
            Logger.logError("Помилка експорту подій у файл: " + filename, e);
            throw new AppException(AppException.ErrorType.DATABASE_ERROR,
                    "Не вдалося експортувати події: " + e.getMessage());
        }
    }



    private static String serializeEventsToJson(List<Event> events) {
        if (events == null || events.isEmpty()) {
            return "{\n  \"events\": []\n}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"events\": [\n");

        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            json.append("    {\n");
            json.append("      \"eventId\": \"").append(escapeJson(event.getEventId())).append("\",\n");
            json.append("      \"nameOfEvent\": \"").append(escapeJson(event.getNameOfEvent())).append("\",\n");
            json.append("      \"infoOfEvent\": \"").append(escapeJson(event.getInfoOfEvent())).append("\",\n");
            json.append("      \"timeOfEvent\": \"").append(escapeJson(event.getTimeOfEvent())).append("\",\n");
            json.append("      \"priceOfEvent\": ").append(event.getPriceOfEvent()).append(",\n");
            json.append("      \"typeOfEvent\": \"").append(escapeJson(event.getTypeOfEvent())).append("\",\n");
            json.append("      \"ownerUsername\": \"").append(escapeJson(event.getOwnerUsername())).append("\"\n");
            json.append("    }");
            if (i < events.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    private static String serializeUsersToJson(List<User> users) {
        if (users == null || users.isEmpty()) {
            return "{\n  \"users\": []\n}";
        }

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"users\": [\n");

        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            json.append("    {\n");
            json.append("      \"username\": \"").append(escapeJson(user.getNameOfUser())).append("\",\n");
            json.append("      \"password\": \"").append(escapeJson(user.getPassword())).append("\",\n");
            json.append("      \"role\": \"").append(user.getRole().name()).append("\"\n");
            json.append("    }");
            if (i < users.size() - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    // Десеріалізація подій з JSON-рядка
    private static ArrayList<Event> deserializeEventsFromJson(String json) throws AppException {
        ArrayList<Event> events = new ArrayList<>();

        try {
            if (json == null || json.trim().isEmpty()) {
                return events;
            }

            String cleanJson = json.trim();
            if (!cleanJson.startsWith("{") || !cleanJson.endsWith("}")) {
                throw new AppException(AppException.ErrorType.VALIDATION_ERROR, "Невірний формат JSON");
            }

            // Шукаємо ключ "events"
            int keyPos = cleanJson.indexOf("\"events\"");
            if (keyPos == -1) {
                return events;
            }

            int eventsStart = cleanJson.indexOf("[", keyPos);
            if (eventsStart == -1) {
                throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                        "Не знайдено масив подій у JSON");
            }

            eventsStart++; // після '['
            int eventsEnd = cleanJson.indexOf("]", eventsStart);
            if (eventsEnd == -1) {
                throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                        "Невірний формат масиву подій");
            }

            String eventsArray = cleanJson.substring(eventsStart, eventsEnd).trim();
            if (eventsArray.isEmpty()) {
                return events;
            }

            // Розбиваємо на окремі об'єкти подій: { ... }, { ... }, ...
            String[] eventObjects = eventsArray.split("\\},\\s*\\{");

            for (String eventObj : eventObjects) {
                String cleanEventObj = eventObj.trim();
                if (!cleanEventObj.startsWith("{")) {
                    cleanEventObj = "{" + cleanEventObj;
                }
                if (!cleanEventObj.endsWith("}")) {
                    cleanEventObj = cleanEventObj + "}";
                }

                Event event = parseEventObject(cleanEventObj);
                if (event != null) {
                    events.add(event);
                }
            }

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Помилка парсингу JSON подій: " + e.getMessage());
        }

        return events;
    }

    // Десеріалізація користувачів з JSON-рядка
    private static ArrayList<User> deserializeUsersFromJson(String json) throws AppException {
        ArrayList<User> users = new ArrayList<>();

        try {
            if (json == null || json.trim().isEmpty()) {
                return users;
            }

            String cleanJson = json.trim();
            if (!cleanJson.startsWith("{") || !cleanJson.endsWith("}")) {
                throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                        "Невірний формат JSON користувачів");
            }

            // Шукаємо ключ "users"
            int keyPos = cleanJson.indexOf("\"users\"");
            if (keyPos == -1) {
                return users;
            }

            int usersStart = cleanJson.indexOf("[", keyPos);
            if (usersStart == -1) {
                throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                        "Не знайдено масив користувачів у JSON");
            }

            usersStart++; // після '['
            int usersEnd = cleanJson.indexOf("]", usersStart);
            if (usersEnd == -1) {
                throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                        "Невірний формат масиву користувачів");
            }

            String usersArray = cleanJson.substring(usersStart, usersEnd).trim();
            if (usersArray.isEmpty()) {
                return users;
            }

            String[] userObjects = usersArray.split("\\},\\s*\\{");

            for (String userObj : userObjects) {
                String cleanUserObj = userObj.trim();
                if (!cleanUserObj.startsWith("{")) {
                    cleanUserObj = "{" + cleanUserObj;
                }
                if (!cleanUserObj.endsWith("}")) {
                    cleanUserObj = cleanUserObj + "}";
                }

                User user = parseUserObject(cleanUserObj);
                if (user != null) {
                    users.add(user);
                }
            }

        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Помилка парсингу JSON користувачів: " + e.getMessage());
        }

        return users;
    }

    // Парсинг одного об'єкта події
    private static Event parseEventObject(String eventJson) throws AppException {
        try {
            String eventId = extractStringValue(eventJson, "eventId");
            String nameOfEvent = extractStringValue(eventJson, "nameOfEvent");
            String infoOfEvent = extractStringValue(eventJson, "infoOfEvent");
            String timeOfEvent = extractStringValue(eventJson, "timeOfEvent");
            int priceOfEvent = extractIntValue(eventJson, "priceOfEvent");
            String typeOfEvent = extractStringValue(eventJson, "typeOfEvent");
            String ownerUsername = extractStringValue(eventJson, "ownerUsername");

            if (eventId == null || nameOfEvent == null || timeOfEvent == null
                    || typeOfEvent == null || ownerUsername == null) {
                Logger.logWarning("Пропущено подію з неповними даними: " + eventJson);
                return null;
            }

            Event event = new Event(
                    nameOfEvent,
                    infoOfEvent != null ? infoOfEvent : "",
                    timeOfEvent,
                    priceOfEvent,
                    typeOfEvent,
                    ownerUsername
            );

            // Проставляємо правильний eventId через рефлексію
            try {
                Field eventIdField = Event.class.getDeclaredField("eventId");
                eventIdField.setAccessible(true);
                eventIdField.set(event, eventId);
            } catch (Exception ex) {
                Logger.logWarning("Не вдалося встановити eventId через рефлексію: " + ex.getMessage());
            }

            return event;

        } catch (Exception e) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Помилка парсингу об'єкта події: " + e.getMessage());
        }
    }

    // Парсинг одного об'єкта користувача
    private static User parseUserObject(String userJson) throws AppException {
        try {
            String username = extractStringValue(userJson, "username");
            String password = extractStringValue(userJson, "password");
            String roleStr = extractStringValue(userJson, "role");

            if (username == null || password == null || roleStr == null) {
                Logger.logWarning("Пропущено користувача з неповними даними: " + userJson);
                return null;
            }

            User user = new User();

            try {
                Field usernameField = User.class.getDeclaredField("username");
                Field passwordField = User.class.getDeclaredField("password");
                Field roleField = User.class.getDeclaredField("role");

                usernameField.setAccessible(true);
                passwordField.setAccessible(true);
                roleField.setAccessible(true);

                usernameField.set(user, username);
                passwordField.set(user, password);

                Role role;
                try {
                    role = Role.valueOf(roleStr);
                } catch (IllegalArgumentException ex) {
                    role = Role.USER;
                }
                roleField.set(user, role);

            } catch (Exception ex) {
                Logger.logWarning("Не вдалося встановити поля користувача через рефлексію: " + ex.getMessage());
            }

            return user;

        } catch (Exception e) {
            throw new AppException(AppException.ErrorType.VALIDATION_ERROR,
                    "Помилка парсингу об'єкта користувача: " + e.getMessage());
        }
    }



    // Строкове значення: враховуємо пробіл після двокрапки
    private static String extractStringValue(String json, String key) {
        if (json == null || key == null) return null;

        String searchKey = "\"" + key + "\"";
        int keyPos = json.indexOf(searchKey);
        if (keyPos == -1) return null;

        int colonPos = json.indexOf(":", keyPos + searchKey.length());
        if (colonPos == -1) return null;

        int start = colonPos + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }

        if (start >= json.length() || json.charAt(start) != '"') {
            return null;
        }
        start++;

        StringBuilder sb = new StringBuilder();
        boolean escape = false;

        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);

            if (escape) {
                sb.append(c);
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                return unescapeJson(sb.toString());
            } else {
                sb.append(c);
            }
        }

        return null;
    }

    private static int extractIntValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int start = json.indexOf(searchKey);
        if (start == -1) return 0;

        start += searchKey.length();
        int end = json.indexOf(",", start);
        if (end == -1) {
            end = json.indexOf("}", start);
        }
        if (end == -1) return 0;

        try {
            String valueStr = json.substring(start, end).trim();
            return Integer.parseInt(valueStr);
        } catch (NumberFormatException e) {
            Logger.logWarning("Не вдалося перетворити число: " + key + " в JSON: " + e.getMessage());
            return 0;
        }
    }



    private static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String unescapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\b", "\b")
                .replace("\\f", "\f")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
}