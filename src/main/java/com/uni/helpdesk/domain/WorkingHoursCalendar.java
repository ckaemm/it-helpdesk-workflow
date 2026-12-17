package com.uni.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Counts working time: Monday to Friday, 08:30-12:30 and 13:30-17:30, Europe/Istanbul.
 */
public class WorkingHoursCalendar {

    // Scaffold for the REQ-09 red step: no working hours rule is implemented yet.

    public Instant addWorkingTime(Instant start, Duration duration) {
        return start;
    }

    public Duration workingTimeBetween(Instant start, Instant end) {
        return Duration.ZERO;
    }
}
