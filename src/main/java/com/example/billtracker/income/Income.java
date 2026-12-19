package com.example.billtracker.income;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.billtracker.bill.RepeatRule;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A pay schedule, for example "paycheck, every 2 weeks, next on Jan 10". */
@Entity
@Table(name = "incomes")
public class Income {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // A pay date the schedule is based on. The real "next payday" is worked out from it,
    // so nobody has to edit it after every payday.
    @Column(nullable = false)
    private LocalDate nextDate;

    // The day of month of the first pay date (see Schedule).
    @Column(nullable = false)
    private int anchorDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepeatRule repeatRule;

    protected Income() {
        // required by JPA
    }

    public Income(Long userId, String name, BigDecimal amount, LocalDate nextDate, RepeatRule repeatRule) {
        this.userId = userId;
        this.name = name;
        this.amount = amount;
        this.nextDate = nextDate;
        this.anchorDay = nextDate.getDayOfMonth();
        this.repeatRule = repeatRule;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getName() { return name; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getNextDate() { return nextDate; }
    public int getAnchorDay() { return anchorDay; }
    public RepeatRule getRepeatRule() { return repeatRule; }
}
