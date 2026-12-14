package com.example.billtracker.bill;

import java.time.LocalDate;

/*
final class means no other class can extend it.
The private constructor means nobody can write new Schedule().
This is a utility class: it holds only static methods, so creating an object would make no sense.
 It’s a common Java pattern.
 */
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

    /*
    switch (rule) { ... } used as a value is a switch expression, available in modern Java.
    It chooses one branch and the result is assigned to next.
The -> arrows mean you don’t need break, and branches don’t fall through into each other.
There is no default branch because the compiler checks that every enum value is covered.
If you add a new RepeatRule later, this code won’t compile until you handle it,
which catches mistakes early.
LocalDate is immutable. current.plusMonths(1) doesn’t change current. It returns a new date.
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
