package com.example.demo.show.domain;

/**
 * Show time slots — AFTERNOON shows get 20% discount.
 */
public enum ShowTime {
    MORNING("10:00"),
    AFTERNOON("14:00"),
    EVENING("17:00"),
    NIGHT("20:00");

    private final String time;

    ShowTime(String time) { this.time = time; }

    public String getTime() { return time; }

    public boolean isAfternoon() { return this == AFTERNOON; }
}

