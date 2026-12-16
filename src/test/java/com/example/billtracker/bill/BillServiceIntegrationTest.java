package com.example.billtracker.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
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

import com.example.billtracker.auth.User;
import com.example.billtracker.auth.UserRepository;
import com.example.billtracker.bill.BillDtos.BillRequest;
import com.example.billtracker.bill.BillDtos.BillResponse;

/**
 * Integration test: the real Spring app against a REAL PostgreSQL running in Docker.
 * Every bill now belongs to a user, so the tests create two users: Anna and Ben.
 */
@SpringBootTest
@Testcontainers
class BillServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    BillService service;

    @Autowired
    BillRepository bills;

    @Autowired
    PaymentRepository payments;

    @Autowired
    UserRepository users;

    Long anna;
    Long ben;

    @BeforeEach
    void setUp() {
        payments.deleteAll(); // payments first: they point to bills
        bills.deleteAll();    // bills next: they point to users
        users.deleteAll();
        anna = users.save(new User("anna@example.com", "not-a-real-hash", Instant.now())).getId();
        ben = users.save(new User("ben@example.com", "not-a-real-hash", Instant.now())).getId();
    }

    @Test
    void listReturnsOnlyYourOwnActiveBillsSortedByDueDate() {
        service.create(anna, request("Rent", "1200.00", LocalDate.of(2027, 2, 1), RepeatRule.MONTHLY));
        service.create(anna, request("Internet", "59.99", LocalDate.of(2027, 1, 15), RepeatRule.MONTHLY));
        service.create(ben, request("Gym", "25.00", LocalDate.of(2027, 1, 5), RepeatRule.MONTHLY));

        List<String> annasBills = service.list(anna).stream().map(BillResponse::name).toList();
        List<String> bensBills = service.list(ben).stream().map(BillResponse::name).toList();

        assertEquals(List.of("Internet", "Rent"), annasBills);
        assertEquals(List.of("Gym"), bensBills);
    }

    @Test
    void otherUsersCannotSeeChangeOrDeleteYourBill() {
        BillResponse bill = service.create(anna,
                request("Internet", "59.99", LocalDate.of(2027, 1, 31), RepeatRule.MONTHLY));

        assertThrows(NotFoundException.class, () -> service.get(ben, bill.id()));
        assertThrows(NotFoundException.class, () -> service.markPaid(ben, bill.id()));
        assertThrows(NotFoundException.class, () -> service.payments(ben, bill.id()));
        assertThrows(NotFoundException.class, () -> service.update(ben, bill.id(),
                request("Hacked", "1.00", LocalDate.of(2027, 1, 31), RepeatRule.NONE)));
        assertThrows(NotFoundException.class, () -> service.delete(ben, bill.id()));

        // Anna's bill is still there and unchanged.
        assertEquals(1, service.list(anna).size());
        assertEquals("Internet", service.get(anna, bill.id()).name());
    }

    @Test
    void payingMonthlyBillDueOn31stKeepsAnchorDayAndRecordsPayments() {
        BillResponse bill = service.create(anna,
                request("Internet", "59.99", LocalDate.of(2027, 1, 31), RepeatRule.MONTHLY));

        BillResponse afterFirst = service.markPaid(anna, bill.id());
        BillResponse afterSecond = service.markPaid(anna, bill.id());

        assertEquals(LocalDate.of(2027, 2, 28), afterFirst.dueDate());
        assertEquals(LocalDate.of(2027, 3, 31), afterSecond.dueDate());
        assertEquals(2, service.payments(anna, bill.id()).size());
        assertEquals(new BigDecimal("59.99"), service.payments(anna, bill.id()).get(0).amount());
    }

    @Test
    void payingOneTimeBillCompletesItAndCannotBePaidTwice() {
        BillResponse bill = service.create(anna,
                request("Parking fine", "40.00", LocalDate.of(2027, 5, 10), RepeatRule.NONE));

        BillResponse paid = service.markPaid(anna, bill.id());

        assertFalse(paid.active());
        assertTrue(service.list(anna).isEmpty());
        assertThrows(IllegalStateException.class, () -> service.markPaid(anna, bill.id()));
    }

    @Test
    void gettingUnknownBillThrowsNotFound() {
        assertThrows(NotFoundException.class, () -> service.get(anna, 999_999L));
    }

    @Test
    void deletingBillAlsoDeletesItsPayments() {
        BillResponse bill = service.create(anna,
                request("Phone", "30.00", LocalDate.of(2027, 1, 20), RepeatRule.MONTHLY));
        service.markPaid(anna, bill.id());

        service.delete(anna, bill.id());

        assertEquals(0, payments.count());
        assertThrows(NotFoundException.class, () -> service.get(anna, bill.id()));
    }

    private static BillRequest request(String name, String amount, LocalDate dueDate, RepeatRule rule) {
        return new BillRequest(name, new BigDecimal(amount), dueDate, rule);
    }
}