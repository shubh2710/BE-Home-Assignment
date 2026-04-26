package com.sporty.betting.model;

import jakarta.validation.constraints.NotBlank;

public class EventOutcome {

    @NotBlank(message = "eventId must not be blank")
    private String eventId;

    @NotBlank(message = "eventName must not be blank")
    private String eventName;

    @NotBlank(message = "eventWinnerId must not be blank")
    private String eventWinnerId;

    public EventOutcome() {}

    public EventOutcome(String eventId, String eventName, String eventWinnerId) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventWinnerId = eventWinnerId;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getEventWinnerId() { return eventWinnerId; }
    public void setEventWinnerId(String eventWinnerId) { this.eventWinnerId = eventWinnerId; }

    @Override
    public String toString() {
        return "EventOutcome{eventId='" + eventId + "', eventName='" + eventName + "', eventWinnerId='" + eventWinnerId + "'}";
    }
}
