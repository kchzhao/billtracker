package com.example.billtracker.bill;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/*
The ; after UPCOMING is required because the enum has a method after its values.
public static: static means you call the method on the class itself, as in BillStatus.of(...),
without creating an object first.
BillStatus before of is the return type. The method gives back one of the four values.
LocalDate is Java’s date-only type (no time or time zone). It’s imported at the top of the file.
ChronoUnit.DAYS.between(today, dueDate) counts the days from today to dueDate. If the due date is
in the past, the result is negative. It returns a long, which is why the variable is long, not int.
The if chain checks the cases in order. Each return ends the method immediately, so later checks
only run if earlier ones didn’t match. Mentally run it with days = 3: it isn’t below 0, isn’t 0,
but is at most 7, so the answer is DUE_SOON.
 */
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
