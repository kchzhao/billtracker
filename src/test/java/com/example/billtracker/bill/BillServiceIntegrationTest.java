package com.example.billtracker.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.example.billtracker.bill.BillDtos.BillRequest;
import com.example.billtracker.bill.BillDtos.BillResponse;

/**
 * Integration test: starts the real Spring app against a REAL PostgreSQL running in Docker.
 * It checks that the Flyway migration, the JPA entities, the transactions and the
 * business logic all work together.
 */
@SpringBootTest
@Testcontainers
class BillServiceIntegrationTest {

    // A throwaway PostgreSQL that exists only while the tests run.
    // @ServiceConnection tells Spring Boot to use it instead of the database in application.properties.
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    BillService service;

    @Autowired
    BillRepository bills;

    @Autowired
    PaymentRepository payments;

    @BeforeEach
    void cleanDatabase() {
        payments.deleteAll(); // payments first: they point to bills
        bills.deleteAll();
    }

    @Test
    void listReturnsActiveBillsSortedByDueDate() {
        service.create(request("Rent", "1200.00", LocalDate.of(2027, 2, 1), RepeatRule.MONTHLY));
        service.create(request("Internet", "59.99", LocalDate.of(2027, 1, 15), RepeatRule.MONTHLY));

        List<String> names = service.list().stream().map(BillResponse::name).toList();

        assertEquals(List.of("Internet", "Rent"), names);
    }

    @Test
    void payingMonthlyBillDueOn31stKeepsAnchorDayAndRecordsPayments() {
        BillResponse bill = service.create(
                request("Internet", "59.99", LocalDate.of(2027, 1, 31), RepeatRule.MONTHLY));

        BillResponse afterFirst = service.markPaid(bill.id());
        BillResponse afterSecond = service.markPaid(bill.id());

        assertEquals(LocalDate.of(2027, 2, 28), afterFirst.dueDate());
        assertEquals(LocalDate.of(2027, 3, 31), afterSecond.dueDate());
        assertEquals(2, service.payments(bill.id()).size());
        assertEquals(new BigDecimal("59.99"), service.payments(bill.id()).get(0).amount());
    }

    @Test
    void payingOneTimeBillCompletesItAndCannotBePaidTwice() {
        BillResponse bill = service.create(
                request("Parking fine", "40.00", LocalDate.of(2027, 5, 10), RepeatRule.NONE));

        BillResponse paid = service.markPaid(bill.id());

        assertFalse(paid.active());
        assertTrue(service.list().isEmpty());
        assertThrows(IllegalStateException.class, () -> service.markPaid(bill.id()));
    }

    @Test
    void gettingUnknownBillThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> service.get(999_999L));
    }

    @Test
    void deletingBillAlsoDeletesItsPayments() {
        BillResponse bill = service.create(
                request("Phone", "30.00", LocalDate.of(2027, 1, 20), RepeatRule.MONTHLY));
        service.markPaid(bill.id());

        service.delete(bill.id());

        assertEquals(0, payments.count());
        assertThrows(NotFoundException.class, () -> service.get(bill.id()));
    }

    private static BillRequest request(String name, String amount, LocalDate dueDate, RepeatRule rule) {
        return new BillRequest(name, new BigDecimal(amount), dueDate, rule);
    }
}