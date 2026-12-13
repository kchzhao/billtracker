package com.example.billtracker.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ScheduleTest {

    @Test
    void weeklyAddsSevenDays() {
        LocalDate next = Schedule.nextDueDate(LocalDate.of(2027, 3, 1), RepeatRule.WEEKLY, 1);
        assertEquals(LocalDate.of(2027, 3, 8), next);
    }

    @Test
    void monthlyOn31stDoesNotDrift() {
        LocalDate feb = Schedule.nextDueDate(LocalDate.of(2027, 1, 31), RepeatRule.MONTHLY, 31);
        assertEquals(LocalDate.of(2027, 2, 28), feb);

        LocalDate mar = Schedule.nextDueDate(feb, RepeatRule.MONTHLY, 31);
        assertEquals(LocalDate.of(2027, 3, 31), mar); // back to the 31st, not the 28th
    }

    @Test
    void monthlyHandlesLeapYear() {
        LocalDate next = Schedule.nextDueDate(LocalDate.of(2028, 1, 31), RepeatRule.MONTHLY, 31);
        assertEquals(LocalDate.of(2028, 2, 29), next);
    }

    @Test
    void quarterlyKeepsAnchorDay() {
        LocalDate next = Schedule.nextDueDate(LocalDate.of(2026, 11, 30), RepeatRule.QUARTERLY, 30);
        assertEquals(LocalDate.of(2027, 2, 28), next);
    }

    @Test
    void yearlyOnLeapDayFallsBackToFeb28() {
        LocalDate next = Schedule.nextDueDate(LocalDate.of(2028, 2, 29), RepeatRule.YEARLY, 29);
        assertEquals(LocalDate.of(2029, 2, 28), next);
    }

    @Test
    void noRepeatKeepsTheSameDate() {
        LocalDate date = LocalDate.of(2027, 5, 10);
        assertEquals(date, Schedule.nextDueDate(date, RepeatRule.NONE, 10));
    }
}
