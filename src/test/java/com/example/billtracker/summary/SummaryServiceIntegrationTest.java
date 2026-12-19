package com.example.billtracker.summary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.billtracker.auth.User;
import com.example.billtracker.auth.UserRepository;
import com.example.billtracker.bill.BillDtos.BillRequest;
import com.example.billtracker.bill.BillDtos.BillResponse;
import com.example.billtracker.bill.BillRepository;
import com.example.billtracker.bill.BillService;
import com.example.billtracker.bill.NotFoundException;
import com.example.billtracker.bill.PaymentRepository;
import com.example.billtracker.bill.RepeatRule;
import com.example.billtracker.income.IncomeDtos.IncomeRequest;
import com.example.billtracker.income.IncomeDtos.IncomeResponse;
import com.example.billtracker.income.IncomeRepository;
import com.example.billtracker.income.IncomeService;
import com.example.billtracker.summary.SummaryDtos.SummaryResponse;

/** Runs against a real PostgreSQL in Docker. Dates are relative to today so the test never goes stale. */
@SpringBootTest
@Testcontainers
class SummaryServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    SummaryService summaries;

    @Autowired
    IncomeService incomeService;

    @Autowired
    BillService billService;

    @Autowired
    IncomeRepository incomes;

    @Autowired
    PaymentRepository payments;

    @Autowired
    BillRepository bills;

    @Autowired
    UserRepository users;

    Long anna;
    Long ben;

    @BeforeEach
    void setUp() {
        incomes.deleteAll();  // children first: they point to users
        payments.deleteAll();
        bills.deleteAll();
        users.deleteAll();
        anna = users.save(new User("anna@example.com", "not-a-real-hash", Instant.now())).getId();
        ben = users.save(new User("ben@example.com", "not-a-real-hash", Instant.now())).getId();
    }

    @Test
    void withoutIncomeThereIsNoPaydayAndNoSafeToSpend() {
        summaries.setBalance(anna, new BigDecimal("500.00"));

        SummaryResponse summary = summaries.summary(anna);

        assertEquals(0, new BigDecimal("500.00").compareTo(summary.balance()));
        assertNull(summary.nextPayday());
        assertNull(summary.safeToSpend());
    }

    @Test
    void safeToSpendIsBalanceMinusBillsDueBeforeTheNextPayday() {
        LocalDate today = LocalDate.now();
        summaries.setBalance(anna, new BigDecimal("900.00"));
        incomeService.create(anna, new IncomeRequest(
                "Paycheck", new BigDecimal("2000.00"), today.plusDays(10), RepeatRule.BIWEEKLY));
        billService.create(anna, bill("Phone", "100.00", today.plusDays(3)));
        billService.create(anna, bill("Internet", "50.00", today.plusDays(5)));
        billService.create(anna, bill("Insurance", "70.00", today.plusDays(20))); // after payday

        SummaryResponse summary = summaries.summary(anna);

        assertEquals(today.plusDays(10), summary.nextPayday());
        assertEquals(2, summary.billsBeforePayday());
        assertEquals(0, new BigDecimal("150.00").compareTo(summary.billsTotal()));
        assertEquals(0, new BigDecimal("750.00").compareTo(summary.safeToSpend()));
    }

    @Test
    void payingABillTakesItsAmountOutOfTheBalanceSoSafeToSpendStaysHonest() {
        LocalDate today = LocalDate.now();
        summaries.setBalance(anna, new BigDecimal("900.00"));
        incomeService.create(anna, new IncomeRequest(
                "Paycheck", new BigDecimal("2000.00"), today.plusDays(10), RepeatRule.BIWEEKLY));
        BillResponse phone = billService.create(anna, bill("Phone", "100.00", today.plusDays(3)));

        // Before paying: 900 - 100 = 800 is safe to spend.
        assertEquals(0, new BigDecimal("800.00").compareTo(summaries.summary(anna).safeToSpend()));

        billService.markPaid(anna, phone.id());

        // After paying: the balance is 800, the bill has moved a month ahead, so 800 is still safe.
        SummaryResponse after = summaries.summary(anna);
        assertEquals(0, new BigDecimal("800.00").compareTo(after.balance()));
        assertEquals(0, new BigDecimal("800.00").compareTo(after.safeToSpend()));
    }

    @Test
    void ifTodayIsPaydayTheFollowingPaydayIsUsed() {
        LocalDate today = LocalDate.now();
        incomeService.create(anna, new IncomeRequest(
                "Paycheck", new BigDecimal("1000.00"), today, RepeatRule.WEEKLY));

        SummaryResponse summary = summaries.summary(anna);

        assertEquals(today.plusDays(7), summary.nextPayday());
    }

    @Test
    void otherUsersCannotSeeOrDeleteYourIncome() {
        IncomeResponse income = incomeService.create(anna, new IncomeRequest(
                "Paycheck", new BigDecimal("1000.00"), LocalDate.now().plusDays(5), RepeatRule.MONTHLY));

        assertThrows(NotFoundException.class, () -> incomeService.delete(ben, income.id()));
        assertTrue(incomeService.list(ben).isEmpty());
        assertNull(summaries.summary(ben).nextPayday());
        assertEquals(1, incomeService.list(anna).size());
    }

    private static BillRequest bill(String name, String amount, LocalDate due) {
        return new BillRequest(name, new BigDecimal(amount), due, RepeatRule.MONTHLY);
    }
}