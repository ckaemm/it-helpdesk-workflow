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

    private static final LocalTime MORNING_START = LocalTime.of(8, 30);
    private static final LocalTime MORNING_END = LocalTime.of(12, 30);
    private static final LocalTime AFTERNOON_START = LocalTime.of(13, 30);
    private static final LocalTime AFTERNOON_END = LocalTime.of(17, 30);

    /**
     * Returns the moment when the given amount of working time has passed since the start.
     */
    public Instant addWorkingTime(Instant start, Duration duration) {
        Duration remaining = duration;
        for (LocalDate day = dayOf(start); ; day = day.plusDays(1)) {
            for (Interval interval : workingIntervalsOf(day)) {
                Instant from = later(start, interval.start());
                Duration available = timeBetween(from, interval.end());
                if (!available.isZero() && remaining.compareTo(available) <= 0) {
                    return from.plus(remaining);
                }
                remaining = remaining.minus(available);
            }
        }
    }

    /**
     * Returns the working time between two moments.
     */
    public Duration workingTimeBetween(Instant start, Instant end) {
        Duration total = Duration.ZERO;
        LocalDate lastDay = dayOf(end);
        for (LocalDate day = dayOf(start); !day.isAfter(lastDay); day = day.plusDays(1)) {
            for (Interval interval : workingIntervalsOf(day)) {
                total = total.plus(timeBetween(later(start, interval.start()), earlier(end, interval.end())));
            }
        }
        return total;
    }

    public Instant reopeningCutoff(Instant resolvedAt) {
        var cutoff = resolvedAt.atZone(ZONE);
        int remaining = 3;
        while (remaining > 0) {
            cutoff = cutoff.plusDays(1);
            if (isWeekday(cutoff.toLocalDate())) {
                remaining--;
            }
        }
        return cutoff.toInstant();
    }

    private static boolean isWeekday(LocalDate day) {
        return day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    private static List<Interval> workingIntervalsOf(LocalDate day) {
        if (!isWeekday(day)) {
            return List.of();
        }
        return List.of(
                new Interval(at(day, MORNING_START), at(day, MORNING_END)),
                new Interval(at(day, AFTERNOON_START), at(day, AFTERNOON_END)));
    }

    /** Returns zero when the start is not before the end. */
    private static Duration timeBetween(Instant start, Instant end) {
        return start.isBefore(end) ? Duration.between(start, end) : Duration.ZERO;
    }

    private static LocalDate dayOf(Instant moment) {
        return moment.atZone(ZONE).toLocalDate();
    }

    private static Instant at(LocalDate day, LocalTime time) {
        return day.atTime(time).atZone(ZONE).toInstant();
    }

    private static Instant later(Instant first, Instant second) {
        return first.isAfter(second) ? first : second;
    }

    private static Instant earlier(Instant first, Instant second) {
        return first.isBefore(second) ? first : second;
    }

    private record Interval(Instant start, Instant end) {
    }
}
