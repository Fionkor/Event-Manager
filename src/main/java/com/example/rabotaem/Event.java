package com.example.rabotaem;

import java.util.UUID;

public class Event {
    private final String eventId;
    private String nameOfEvent;
    private String infoOfEvent;
    private String timeOfEvent;
    private int priceOfEvent;
    private String typeOfEvent;
    private String ownerUsername;

    public Event() {
        this.eventId = "EVENT_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public Event(String nameOfEvent, String infoOfEvent, String timeOfEvent,
                 int priceOfEvent, String typeOfEvent, String ownerUsername) {
        this.eventId = "EVENT_" + UUID.randomUUID().toString().substring(0, 8);
        this.nameOfEvent = nameOfEvent;
        this.infoOfEvent = infoOfEvent;
        this.timeOfEvent = timeOfEvent;
        this.priceOfEvent = priceOfEvent;
        this.typeOfEvent = typeOfEvent;
        this.ownerUsername = ownerUsername;
    }

    // Геттери
    public String getEventId() {
        return eventId;
    }

    public String getNameOfEvent() {
        return nameOfEvent != null ? nameOfEvent : "";
    }

    public String getInfoOfEvent() {
        return infoOfEvent != null ? infoOfEvent : "";
    }

    public String getTimeOfEvent() {
        return timeOfEvent != null ? timeOfEvent : "";
    }

    public int getPriceOfEvent() {
        return priceOfEvent;
    }

    public String getTypeOfEvent() {
        return typeOfEvent != null ? typeOfEvent : "";
    }

    public String getOwnerUsername() {
        return ownerUsername != null ? ownerUsername : "";
    }

    // Сеттери
    public void setNameOfEvent(String nameOfEvent) {
        this.nameOfEvent = nameOfEvent;
    }

    public void setInfoOfEvent(String infoOfEvent) {
        this.infoOfEvent = infoOfEvent;
    }

    public void setTimeOfEvent(String timeOfEvent) {
        this.timeOfEvent = timeOfEvent;
    }

    public void setPriceOfEvent(int priceOfEvent) {
        this.priceOfEvent = priceOfEvent;
    }

    public void setTypeOfEvent(String typeOfEvent) {
        this.typeOfEvent = typeOfEvent;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    // Валідація
    public boolean validateEvent() {
        try {
            if (nameOfEvent == null || nameOfEvent.trim().isEmpty()) return false;
            if (timeOfEvent == null || timeOfEvent.trim().isEmpty()) return false;
            if (typeOfEvent == null || typeOfEvent.trim().isEmpty()) return false;
            if (ownerUsername == null || ownerUsername.trim().isEmpty()) return false;
            if (priceOfEvent < 0) return false;

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean canModify(User user) {
        if (user == null) return false;
        return user.isAdmin() || (ownerUsername != null && ownerUsername.equals(user.getNameOfUser()));
    }

    // Метод для редагування події
    public void editEvent(User currentUser) {
        // У графічному інтерфейсі цей метод може використовуватися для логування
        // або для простого оновлення даних, якщо редагування відбувається напряму
        Logger.logInfo("Подію відредаговано: " + nameOfEvent + " користувачем: " + currentUser.getNameOfUser());

        // У реальному додатку тут може бути логіка оновлення події
        // Наприклад, якщо дані вже були змінені через UI, цей метод просто підтверджує зміну
    }

    @Override
    public String toString() {
        return nameOfEvent + " | " + timeOfEvent + " | " + priceOfEvent + "$ | " + typeOfEvent;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Event event = (Event) obj;
        return eventId.equals(event.eventId);
    }

    @Override
    public int hashCode() {
        return eventId.hashCode();
    }
}