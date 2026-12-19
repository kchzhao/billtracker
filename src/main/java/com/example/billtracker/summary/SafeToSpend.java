package com.example.billtracker.summary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.billtracker.bill.RepeatRule;
import com.example.billtracker.bill.Schedule;

/**
 * The "safe to spend" calculation. Plain Java with no Spring and no database,
 * so every rule can be unit tested.
 *
 * Rules:
 *  - a bill counts if it is due BEFORE the next payday (a bill due on payday does not count,
 *    because the paycheck arrives that day)
 *  - overdue bills count, because they still have to be paid
 *  - a repeating bill counts every time it falls before payday (a weekly bill can count several times)
 */
public final class SafeToSpend {

    private SafeToSpend() {
    }

    public record BillInfo(LocalDate dueDate, RepeatRule repeatRule, int anchorDay, BigDecimal amount) {
    }

    public record Result(BigDecimal billsTotal, int billsCount, BigDecimal safeToSpend) {
    }

    public static Result calculate(BigDecimal balance, LocalDate payday, List<BillInfo> bills) {
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;

        for (BillInfo bill : bills) {
            LocalDate due = bill.dueDate();
            int steps = 0;
            while (due.isBefore(payday)) {
                total = total.add(bill.amount());
                count++;
                if (bill.repeatRule() == RepeatRule.NONE || ++steps > 1_000) {
                    break;
                }
                due = Schedule.nextDueDate(due, bill.repeatRule(), bill.anchorDay());
            }
        }
        return new Result(total, count, balance.subtract(total));
    }
}
