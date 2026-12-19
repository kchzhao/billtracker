package com.example.billtracker.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ScheduleNextOnOrAfterTest {

    @Test
    void biweeklyAddsFourteenDays() {
        LocalDate next = Schedule.nextDueDate(LocalDate.of(2027, 1, 1), RepeatRule.BIWEEKLY, 1);
        assertEquals(LocalDate.of(2027, 1, 15), next);
    }

    @Test
    void weeklySkipsForwardToTheFirstDateOnOrAfterTheGivenDay() {
        // Jan 1 -> Jan 8 -> Jan 15 -> Jan 22
        LocalDate next = Schedule.nextOnOrAfter(
                LocalDate.of(2027, 1, 1), RepeatRule.WEEKLY, 1, LocalDate.of(2027, 1, 20));
        assertEquals(LocalDate.of(2027, 1, 22), next);
    }

    @Test
    void dateAlreadyOnOrAfterIsReturnedUnchanged() {
        LocalDate next = Schedule.nextOnOrAfter(
                LocalDate.of(2027, 1, 25), RepeatRule.MONTHLY, 25, LocalDate.of(2027, 1, 20));
        assertEquals(LocalDate.of(2027, 1, 25), next);
    }

    @Test
    void monthlyOn31stStaysOnTheAnchorDay() {
        // Jan 31 -> Feb 28 -> Mar 31. The first date on or after Mar 1 is Mar 31.
        LocalDate next = Schedule.nextOnOrAfter(
                LocalDate.of(2027, 1, 31), RepeatRule.MONTHLY, 31, LocalDate.of(2027, 3, 1));
        assertEquals(LocalDate.of(2027, 3, 31), next);
    }

    @Test
    void oneTimeScheduleReturnsItsOwnDateEvenInThePast() {
        LocalDate past = LocalDate.of(2020, 5, 1);
        assertEquals(past, Schedule.nextOnOrAfter(past, RepeatRule.NONE, 1, LocalDate.of(2027, 1, 1)));
    }
}
