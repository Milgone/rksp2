package ru.rksp.Kondrya.dto;

public class EventCountResponse {

    private long eventCount;
    private String message;

    public EventCountResponse() {
    }

    public EventCountResponse(long eventCount, String message) {
        this.eventCount = eventCount;
        this.message = message;
    }

    public long getEventCount() {
        return eventCount;
    }

    public void setEventCount(long eventCount) {
        this.eventCount = eventCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
