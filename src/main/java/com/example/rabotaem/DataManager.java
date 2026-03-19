package com.example.rabotaem;

import java.util.ArrayList;

public class DataManager {
    private EventList eventList;
    private ArrayList<User> users;

    public DataManager(EventList eventList, ArrayList<User> users) {
        this.eventList = eventList;
        this.users = users;
    }

    public void loadAllData() {
        try {
            // Завантаження подій
            ArrayList<Event> loadedEvents = JsonUtils.loadEventsFromFile("events.json");
            eventList.initializeFromList(loadedEvents);

            // Завантаження користувачів
            ArrayList<User> loadedUsers = JsonUtils.loadUsersFromFile("users.json");
            if (loadedUsers != null && !loadedUsers.isEmpty()) {
                users.clear();
                users.addAll(loadedUsers);
            }
        } catch (Exception e) {
            Logger.logError("Помилка завантаження даних", e);
        }
    }

    public void saveAllData() {
        try {
            JsonUtils.saveEventsToFile(eventList.getAllEvents(), "events.json");
            JsonUtils.saveUsersToFile(users, "users.json");
        } catch (Exception e) {
            Logger.logError("Помилка збереження даних", e);
        }
    }

    public void exportEventsToText() {
        try {
            JsonUtils.exportEventsToFile(eventList.getAllEvents(), "events_export.txt");
        } catch (Exception e) {
            Logger.logError("Помилка експорту подій", e);
        }
    }

    public void createBackup() {
        try {
            JsonUtils.saveEventsToFile(eventList.getAllEvents(), "backup_events.json");
            JsonUtils.saveUsersToFile(users, "backup_users.json");
        } catch (Exception e) {
            Logger.logError("Помилка створення резервної копії", e);
        }
    }
}