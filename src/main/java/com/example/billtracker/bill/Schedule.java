package com.example.billtracker.bill;

import java.time.LocalDate;

/**
 * Pure date logic with no Spring and no database, so it is trivial to unit test.
 */
public final class Schedule {

    private Schedule() {
    }

    /**
     * Returns the next due date.
     *
     * @param anchorDay the day of month the bill was originally due on (e.g. 31).
     *                  Without it, Jan 31 -> Feb 28 -> Mar 28 would "drift" forever.
     */
    public static LocalDate nextDueDate(LocalDate current, RepeatRule rule, int anchorDay) {
        LocalDate next = switch (rule) {
            case NONE -> current;
            case WEEKLY -> current.plusWeeks(1);
            case MONTHLY -> current.plusMonths(1);
            case QUARTERLY -> current.plusMonths(3);
            case YEARLY -> current.plusYears(1);
        };

        if (rule == RepeatRule.NONE || rule == RepeatRule.WEEKLY) {
            return next;
        }
        int day = Math.min(anchorDay, next.lengthOfMonth());
        return next.withDayOfMonth(day);
    }
}
