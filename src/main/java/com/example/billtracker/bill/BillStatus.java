package com.example.billtracker.bill;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum BillStatus {
    OVERDUE, DUE_TODAY, DUE_SOON, UPCOMING;

    /** A bill is "due soon" when it is due within the next 7 days. */
    public static BillStatus of(LocalDate dueDate, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, dueDate);
        if (days < 0) {
            return OVERDUE;
        }
        if (days == 0) {
            return DUE_TODAY;
        }
        if (days <= 7) {
            return DUE_SOON;
        }
        return UPCOMING;
    }
}
