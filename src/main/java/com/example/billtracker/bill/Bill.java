package com.example.billtracker.bill;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bills")
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    // BigDecimal (never double) for money.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate dueDate;

    // The day of month this bill was first due on (see Schedule).
    @Column(nullable = false)
    private int anchorDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepeatRule repeatRule;

    @Column(nullable = false)
    private boolean active = true;

    protected Bill() {
        // required by JPA
    }

    public Bill(String name, BigDecimal amount, LocalDate dueDate, RepeatRule repeatRule) {
        this.name = name;
        this.amount = amount;
        this.dueDate = dueDate;
        this.anchorDay = dueDate.getDayOfMonth();
        this.repeatRule = repeatRule;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public int getAnchorDay() { return anchorDay; }
    public void setAnchorDay(int anchorDay) { this.anchorDay = anchorDay; }
    public RepeatRule getRepeatRule() { return repeatRule; }
    public void setRepeatRule(RepeatRule repeatRule) { this.repeatRule = repeatRule; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
