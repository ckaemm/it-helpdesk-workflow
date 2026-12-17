package com.uni.helpdesk.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Counts working time: Monday to Friday, 08:30-12:30 and 13:30-17:30, Europe/Istanbul.
 * Public holidays are not handled (AS-3).
 */
public class WorkingHoursCalendar {

    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private static final List<Interval> WORKING_INTERVALS = List.of(
            new Interval(LocalTime.of(8, 30), LocalTime.of(12, 30)),
            new Interval(LocalTime.of(13, 30), LocalTime.of(17, 30)));

    /**
     * Returns the moment when the given amount of working time has passed since the start.
     */
    public Instant addWorkingTime(Instant start, Duration duration) {
        Duration remaining = duration;
        LocalDate day = start.atZone(ZONE).toLocalDate();
        while (true) {
            if (isWorkingDay(day)) {
                for (Interval interval : WORKING_INTERVALS) {
                    Instant from = later(start, interval.startOn(day));
                    Instant to = interval.endOn(day);
                    if (from.isBefore(to)) {
                        Duration available = Duration.between(from, to);
                        if (remaining.compareTo(available) <= 0) {
                            return from.plus(remaining);
                        }
                        remaining = remaining.minus(available);
                    }
                }
            }
            day = day.plusDays(1);
        }
    }

    /**
     * Returns the working time between two moments.
     */
    public Duration workingTimeBetween(Instant start, Instant end) {
        Duration total = Duration.ZERO;
        LocalDate lastDay = end.atZone(ZONE).toLocalDate();
        for (LocalDate day = start.atZone(ZONE).toLocalDate(); !day.isAfter(lastDay); day = day.plusDays(1)) {
            if (isWorkingDay(day)) {
                for (Interval interval : WORKING_INTERVALS) {
                    Instant from = later(start, interval.startOn(day));
                    Instant intervalEnd = interval.endOn(day);
                    Instant to = end.isBefore(intervalEnd) ? end : intervalEnd;
                    if (from.isBefore(to)) {
                        total = total.plus(Duration.between(from, to));
                    }
                }
            }
        }
        return total;
    }

    private static boolean isWorkingDay(LocalDate day) {
        return day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    private static Instant later(Instant first, Instant second) {
        return first.isAfter(second) ? first : second;
    }

    private record Interval(LocalTime start, LocalTime end) {

        Instant startOn(LocalDate day) {
            return day.atTime(start).atZone(ZONE).toInstant();
        }

        Instant endOn(LocalDate day) {
            return day.atTime(end).atZone(ZONE).toInstant();
        }
    }
}
