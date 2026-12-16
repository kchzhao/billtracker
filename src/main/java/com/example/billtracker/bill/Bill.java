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
/*
@Entity tells JPA (the Java standard for databases) that this class maps to a database table.
@Table(name = "bills") names that table. Each Bill object becomes one row, and each field becomes
a column.
Tools that do this mapping are called ORMs (object-relational mappers). Here the ORM is Hibernate,
which Spring Data JPA uses behind the scenes.
 */
@Entity
@Table(name = "bills")
public class Bill {

    /*
    @Id marks the primary key, the unique identifier of each row.
@GeneratedValue(strategy = IDENTITY) lets PostgreSQL assign the next number (1, 2, 3...) when a row is
saved. You never set it yourself.
It is Long, not long, because a new Bill has no id yet, so the value must be able to be null.
A primitive long can’t be null.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
/*
@Column customizes the column. nullable = false means the database refuses to save a bill without a name. length = 100 caps the text length.
BigDecimal is Java’s exact decimal type, and precision = 12, scale = 2 means up to 12 digits in total,
2 of them after the decimal point (up to 9,999,999,999.99). double can’t hold 0.10 exactly, which is
why money never uses it.
 */

    // The owner. Set once when the bill is created and never changed (updatable = false).
    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;


    // BigDecimal (never double) for money.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

/*
dueDate is stored as a database date. Hibernate converts the Java name dueDate to the column name
due_date automatically.
anchorDay is the field we just spent time on. It’s an int (not Integer) because it always has a value.
 */
    @Column(nullable = false)
    private LocalDate dueDate;

    // The day of month this bill was first due on (see Schedule).
    @Column(nullable = false)
    private int anchorDay;
/*
EnumType.STRING saves the enum as text ("MONTHLY"). The alternative, ORDINAL, saves the position number
 (0, 1, 2...). That is dangerous: if you ever insert a new value in the middle of the enum, every
 old row silently changes meaning. Always use STRING.
 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepeatRule repeatRule;

    /*
    A bill is active until it’s completed (a one-time bill that has been paid). = true is the default for new bills.
     */
    @Column(nullable = false)
    private boolean active = true;
    /*
    The empty protected constructor exists because Hibernate needs to create blank Bill objects and
    fill them from database rows. protected stops your own code from using it by accident.
The second constructor is the one you use. It makes sure a bill can’t be created half-filled, and
 it calculates anchorDay from the first due date, so nobody can forget to set it.
this.name = name: this.name is the field, and plain name is the parameter with the same name. this
removes the ambiguity.
     */
    protected Bill() {
        // required by JPA
    }

    public Bill(Long userId, String name, BigDecimal amount, LocalDate dueDate, RepeatRule repeatRule) {
        this.userId = userId;
        this.name = name;
        this.amount = amount;
        this.dueDate = dueDate;
        this.anchorDay = dueDate.getDayOfMonth();
        this.repeatRule = repeatRule;
    }
/*
The rest of the file is getters and setters, plain methods that read (getName) and write (setName)
a private field. Fields are private so other code goes through methods, which lets you add checks
later. There’s no setId, because the database owns the id.
 */
public Long getId() { return id; }
    public Long getUserId() { return userId; }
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

