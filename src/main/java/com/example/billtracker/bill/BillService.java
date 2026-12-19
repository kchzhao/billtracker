package com.example.billtracker.bill;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billtracker.auth.User;
import com.example.billtracker.auth.UserRepository;
import com.example.billtracker.bill.BillDtos.BillRequest;
import com.example.billtracker.bill.BillDtos.BillResponse;
import com.example.billtracker.bill.BillDtos.PaymentResponse;

@Service
@Transactional
public class BillService {

    private final BillRepository bills;
    private final PaymentRepository payments;
    private final UserRepository users;
    private final Clock clock;

    public BillService(BillRepository bills, PaymentRepository payments, UserRepository users, Clock clock) {
        this.bills = bills;
        this.payments = payments;
        this.users = users;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<BillResponse> list(Long userId) {
        LocalDate today = today();
        return bills.findByUserIdAndActiveTrueOrderByDueDateAsc(userId).stream()
                .map(b -> toResponse(b, today))
                .toList();
    }

    @Transactional(readOnly = true)
    public BillResponse get(Long userId, Long id) {
        return toResponse(find(userId, id), today());
    }

    public BillResponse create(Long userId, BillRequest request) {
        Bill bill = new Bill(userId, request.name(), request.amount(), request.dueDate(), request.repeatRule());
        return toResponse(bills.save(bill), today());
    }

    public BillResponse update(Long userId, Long id, BillRequest request) {
        Bill bill = find(userId, id);
        bill.setName(request.name());
        bill.setAmount(request.amount());
        bill.setDueDate(request.dueDate());
        bill.setAnchorDay(request.dueDate().getDayOfMonth());
        bill.setRepeatRule(request.repeatRule());
        // No save() needed: the entity is "managed", so changes are written when the transaction commits.
        return toResponse(bill, today());
    }

    public void delete(Long userId, Long id) {
        Bill bill = find(userId, id);
        payments.deleteByBill_Id(id);
        bills.delete(bill);
    }

    /**
     * Records a payment, takes its amount out of the user's balance, and moves the bill
     * to its next due date. One transaction: all of it happens, or none of it does.
     */
    public BillResponse markPaid(Long userId, Long id) {
        Bill bill = find(userId, id);
        if (!bill.isActive()) {
            throw new IllegalStateException("Bill " + id + " is already completed");
        }
        LocalDate today = today();
        payments.save(new Payment(bill, today, bill.getAmount()));

        // The money has left the account, so the balance goes down (it may go below zero).
        User user = users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        user.setBalance(user.getBalance().subtract(bill.getAmount()));

        if (bill.getRepeatRule() == RepeatRule.NONE) {
            bill.setActive(false);
        } else {
            bill.setDueDate(Schedule.nextDueDate(bill.getDueDate(), bill.getRepeatRule(), bill.getAnchorDay()));
        }
        return toResponse(bill, today);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> payments(Long userId, Long id) {
        find(userId, id); // 404 if the bill does not exist OR belongs to someone else
        return payments.findByBill_IdOrderByPaidOnDescIdDesc(id).stream()
                .map(p -> new PaymentResponse(p.getId(), p.getPaidOn(), p.getAmount()))
                .toList();
    }

    // Someone else's bill looks exactly like a bill that doesn't exist (404, not 403),
    // so nobody can discover which bill ids exist.
    private Bill find(Long userId, Long id) {
        return bills.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Bill " + id + " not found"));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static BillResponse toResponse(Bill b, LocalDate today) {
        return new BillResponse(
                b.getId(), b.getName(), b.getAmount(), b.getDueDate(),
                b.getRepeatRule(), b.isActive(), BillStatus.of(b.getDueDate(), today));
    }
}