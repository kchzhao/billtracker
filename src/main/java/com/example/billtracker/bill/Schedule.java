package com.example.billtracker.bill;

import java.time.LocalDate;

/**
 * Pure date logic with no Spring and no database, so it is trivial to unit test.
 * Used for bill due dates and for pay dates.
 */
public final class Schedule {

    private Schedule() {
    }

    /**
     * Returns the next date after {@code current}.
     *
     * @param anchorDay the day of month the schedule was originally on (e.g. 31).
     *                  Without it, Jan 31 -> Feb 28 -> Mar 28 would "drift" forever.
     */
    public static LocalDate nextDueDate(LocalDate current, RepeatRule rule, int anchorDay) {
        LocalDate next = switch (rule) {
            case NONE -> current;
            case WEEKLY -> current.plusWeeks(1);
            case BIWEEKLY -> current.plusWeeks(2);
            case MONTHLY -> current.plusMonths(1);
            case QUARTERLY -> current.plusMonths(3);
            case YEARLY -> current.plusYears(1);
        };

        if (rule == RepeatRule.NONE || rule == RepeatRule.WEEKLY || rule == RepeatRule.BIWEEKLY) {
            return next;
        }
        int day = Math.min(anchorDay, next.lengthOfMonth());
        return next.withDayOfMonth(day);
    }

    /**
     * Returns the first date of the schedule that is on or after {@code from}.
     * For a one-time schedule it returns the date itself, even if it is in the past.
     */
    public static LocalDate nextOnOrAfter(LocalDate current, RepeatRule rule, int anchorDay, LocalDate from) {
        if (rule == RepeatRule.NONE) {
            return current;
        }
        LocalDate date = current;
        int steps = 0;
        while (date.isBefore(from)) {
            date = nextDueDate(date, rule, anchorDay);
            if (++steps > 10_000) {
                throw new IllegalStateException("Schedule did not reach " + from);
            }
        }
        return date;
    }
}