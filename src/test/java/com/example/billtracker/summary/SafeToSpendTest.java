package com.example.billtracker.summary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.billtracker.bill.RepeatRule;
import com.example.billtracker.summary.SafeToSpend.BillInfo;
import com.example.billtracker.summary.SafeToSpend.Result;

class SafeToSpendTest {

    private static final LocalDate PAYDAY = LocalDate.of(2027, 1, 10);

    @Test
    void subtractsOnlyBillsDueBeforePayday() {
        List<BillInfo> bills = List.of(
                bill(LocalDate.of(2027, 1, 1), "600.00", RepeatRule.MONTHLY),  // rent: counts
                bill(LocalDate.of(2027, 1, 5), "50.00", RepeatRule.MONTHLY),   // phone: counts
                bill(LocalDate.of(2027, 1, 20), "60.00", RepeatRule.MONTHLY)); // internet: after payday

        Result result = SafeToSpend.calculate(new BigDecimal("900.00"), PAYDAY, bills);

        assertEquals(2, result.billsCount());
        assertMoney("650.00", result.billsTotal());
        assertMoney("250.00", result.safeToSpend());
    }

    @Test
    void billDueOnPaydayIsNotCounted() {
        Result result = SafeToSpend.calculate(new BigDecimal("500.00"), PAYDAY,
                List.of(bill(PAYDAY, "100.00", RepeatRule.MONTHLY)));

        assertEquals(0, result.billsCount());
        assertMoney("500.00", result.safeToSpend());
    }

    @Test
    void overdueBillIsCountedOnce() {
        // Due Dec 20, so it is overdue. Its next date (Jan 20) is after payday, so it counts once.
        Result result = SafeToSpend.calculate(new BigDecimal("300.00"), PAYDAY,
                List.of(bill(LocalDate.of(2026, 12, 20), "100.00", RepeatRule.MONTHLY)));

        assertEquals(1, result.billsCount());
        assertMoney("200.00", result.safeToSpend());
    }

    @Test
    void weeklyBillCountsEveryTimeItFallsBeforePayday() {
        // Jan 3, 10, 17 and 24 are all before Jan 25.
        Result result = SafeToSpend.calculate(new BigDecimal("100.00"), LocalDate.of(2027, 1, 25),
                List.of(bill(LocalDate.of(2027, 1, 3), "10.00", RepeatRule.WEEKLY)));

        assertEquals(4, result.billsCount());
        assertMoney("40.00", result.billsTotal());
    }

    @Test
    void oneTimeBillIsCountedOnlyOnce() {
        Result result = SafeToSpend.calculate(new BigDecimal("100.00"), LocalDate.of(2027, 3, 1),
                List.of(bill(LocalDate.of(2027, 1, 5), "30.00", RepeatRule.NONE)));

        assertEquals(1, result.billsCount());
        assertMoney("70.00", result.safeToSpend());
    }

    @Test
    void resultCanBeNegativeWhenBillsAreMoreThanTheBalance() {
        Result result = SafeToSpend.calculate(new BigDecimal("100.00"), PAYDAY,
                List.of(bill(LocalDate.of(2027, 1, 2), "150.00", RepeatRule.MONTHLY)));

        assertMoney("-50.00", result.safeToSpend());
    }

    private static BillInfo bill(LocalDate due, String amount, RepeatRule rule) {
        return new BillInfo(due, rule, due.getDayOfMonth(), new BigDecimal(amount));
    }

    // compareTo ignores the number of decimal places, so 650 and 650.00 count as equal.
    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }
}
