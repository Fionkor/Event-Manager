package com.example.rabotaem;

import java.util.ArrayList;

public class EventList {
    private ArrayList<Event> events;

    public EventList() {
        this.events = new ArrayList<>();
    }

    public void initializeFromList(ArrayList<Event> eventsList) {
        if (eventsList == null) return;

        events.clear();
        for (Event event : eventsList) {
            if (event != null && event.validateEvent()) {
                events.add(event);
            }
        }
    }

    public boolean addEvent(Event event) {
        if (event == null || !event.validateEvent()) {
            return false;
        }

        for (Event existingEvent : events) {
            if (existingEvent.getEventId().equals(event.getEventId())) {
                return false;
            }
        }

        events.add(event);
        return true;
    }

    public boolean deleteEvent(String eventId, User currentUser) {
        Event eventToDelete = findEventById(eventId);
        if (eventToDelete == null || !eventToDelete.canModify(currentUser)) {
            return false;
        }

        return events.remove(eventToDelete);
    }

    public ArrayList<Event> getAllEvents() {
        return new ArrayList<>(events);
    }

    public ArrayList<Event> getUserEvents(User user) {
        ArrayList<Event> userEvents = new ArrayList<>();
        for (Event event : events) {
            if (event.getOwnerUsername().equals(user.getNameOfUser())) {
                userEvents.add(event);
            }
        }
        return userEvents;
    }

    public int getUserEventCount(User user) {
        int count = 0;
        for (Event event : events) {
            if (event.getOwnerUsername().equals(user.getNameOfUser())) {
                count++;
            }
        }
        return count;
    }

    public int getEventCount() {
        return events.size();
    }

    public Event findEventById(String eventId) {
        for (Event event : events) {
            if (event.getEventId().equals(eventId)) {
                return event;
            }
        }
        return null;
    }

    public void clearAllEvents() {
        events.clear();
    }
}