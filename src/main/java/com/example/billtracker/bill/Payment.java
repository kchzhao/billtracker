package com.example.billtracker.bill;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
/*
@ManyToOne says many payments belong to one bill. In the database this becomes a column bill_id holding
 the bill’s id, which is called a foreign key.
optional = false means a payment can’t exist without a bill.
fetch = LAZY means that when you load a payment, Hibernate does not load the whole bill straight away.
It loads it only if your code asks for it. The opposite, EAGER, loads it every time, which wastes queries. LAZY is the safe default.
@JoinColumn(name = "bill_id") names the foreign key column.
paidOn and amount work like the matching fields in Bill. The constructor Payment(Bill bill, LocalDate
paidOn, BigDecimal amount) has no setters on purpose: a payment is a historical record and should never
 be edited.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id")
    private Bill bill;

    @Column(nullable = false)
    private LocalDate paidOn;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    protected Payment() {
        // required by JPA
    }

    public Payment(Bill bill, LocalDate paidOn, BigDecimal amount) {
        this.bill = bill;
        this.paidOn = paidOn;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public Bill getBill() { return bill; }
    public LocalDate getPaidOn() { return paidOn; }
    public BigDecimal getAmount() { return amount; }
}
