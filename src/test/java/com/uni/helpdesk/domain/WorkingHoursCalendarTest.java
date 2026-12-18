package com.uni.helpdesk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unit tests for REQ-09 working hours. 2026-12-21 is a Monday. Times are local times in Istanbul.
 */
class WorkingHoursCalendarTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    private final WorkingHoursCalendar calendar = new WorkingHoursCalendar();

    @ParameterizedTest(name = "{0}: {1} + {2} = {3}")
    @CsvSource({
        "inside the morning,        2026-12-21T09:00,    PT1H,  2026-12-21T10:00",
        "over the lunch break,      2026-12-21T10:00,    PT4H,  2026-12-21T15:00",
        "start in the lunch break,  2026-12-21T13:00,    PT8H,  2026-12-22T12:30",
        "start of the lunch break,  2026-12-21T12:30,    PT1H,  2026-12-21T14:30",
        "before the working day,    2026-12-21T07:00,    PT1H,  2026-12-21T09:30",
        "end of the working day,    2026-12-21T17:30,    PT1H,  2026-12-22T09:30",
        "over the weekend,          2026-12-18T16:30,    PT8H,  2026-12-21T16:30",
        "start on Saturday,         2026-12-19T11:00,    PT8H,  2026-12-21T17:30",
        "two working days,          2026-12-21T08:30,    PT16H, 2026-12-22T17:30",
        "one working week,          2026-12-21T08:30,    PT40H, 2026-12-25T17:30",
        "ends with the morning,     2026-12-21T08:30,    PT4H,  2026-12-21T12:30",
        "seconds over the night,    2026-12-21T17:29:59, PT2S,  2026-12-22T08:30:01",
        "holidays are not skipped,  2027-01-01T08:30,    PT1H,  2027-01-01T09:30"
    })
    void addsOnlyWorkingTime(String example, LocalDateTime start, Duration duration, LocalDateTime expected) {
        assertThat(calendar.addWorkingTime(istanbul(start), duration)).isEqualTo(istanbul(expected));
    }

    @ParameterizedTest(name = "{0}: {1} to {2} = {3}")
    @CsvSource({
        "over the lunch break,    2026-12-21T12:00, 2026-12-21T14:00, PT1H",
        "only the lunch break,    2026-12-21T12:45, 2026-12-21T13:15, PT0S",
        "over the night,          2026-12-21T17:00, 2026-12-22T09:00, PT1H",
        "over the weekend,        2026-12-18T16:30, 2026-12-21T16:30, PT8H",
        "only the weekend,        2026-12-19T09:00, 2026-12-20T17:00, PT0S",
        "one calendar week,       2026-12-21T00:00, 2026-12-28T00:00, PT40H",
        "no time,                 2026-12-21T10:00, 2026-12-21T10:00, PT0S"
    })
    void countsOnlyWorkingTimeBetweenTwoMoments(
            String example, LocalDateTime start, LocalDateTime end, Duration expected) {
        assertThat(calendar.workingTimeBetween(istanbul(start), istanbul(end))).isEqualTo(expected);
    }

    @Test
    void usesIstanbulTimeForUtcInstants() {
        // 05:30 UTC is 08:30 in Istanbul, the start of the working day.
        Instant end = calendar.addWorkingTime(Instant.parse("2026-12-21T05:30:00Z"), Duration.ofHours(1));

        assertThat(end).isEqualTo(Instant.parse("2026-12-21T06:30:00Z"));
    }

    private static Instant istanbul(LocalDateTime localTime) {
        return localTime.atZone(ISTANBUL).toInstant();
    }

    @ParameterizedTest
    @CsvSource({
        "2026-12-17T10:00, 2026-12-22T10:00",
        "2026-12-18T20:00, 2026-12-23T20:00",
        "2026-12-19T20:00, 2026-12-23T20:00",
        "2026-12-21T00:15, 2026-12-24T00:15",
        "2026-12-30T12:35, 2027-01-04T12:35"
    })
    void reopeningUsesLocalWeekdaysEvenOutsideWorkingHours(LocalDateTime start, LocalDateTime cutoff) {
        assertThat(calendar.reopeningCutoff(istanbul(start))).isEqualTo(istanbul(cutoff));
    }
}
