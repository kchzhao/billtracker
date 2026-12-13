package com.example.billtracker.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class BillStatusTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    @Test
    void pastDueDateIsOverdue() {
        assertEquals(BillStatus.OVERDUE, BillStatus.of(TODAY.minusDays(1), TODAY));
    }

    @Test
    void sameDayIsDueToday() {
        assertEquals(BillStatus.DUE_TODAY, BillStatus.of(TODAY, TODAY));
    }

    @Test
    void withinSevenDaysIsDueSoon() {
        assertEquals(BillStatus.DUE_SOON, BillStatus.of(TODAY.plusDays(7), TODAY));
    }

    @Test
    void laterThanSevenDaysIsUpcoming() {
        assertEquals(BillStatus.UPCOMING, BillStatus.of(TODAY.plusDays(8), TODAY));
    }
}
