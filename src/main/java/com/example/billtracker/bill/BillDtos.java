package com.example.billtracker.bill;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTOs = the shapes of the JSON the API accepts and returns.
 * We never expose JPA entities directly, so the database can change without breaking clients.
 */

/*
DTO means data transfer object: the shape of the JSON that goes in and out of the API.
We don’t send Bill entities directly, because then every change to the database would break your clients,
 and internal fields like anchorDay would leak out.
public final class BillDtos with a private constructor is a utility-style holder, as in Schedule. It just
groups three nested records.
record is a compact way to write an immutable data class. record PaymentResponse(Long id, LocalDate paidOn,
BigDecimal amount) automatically gives you the fields, a constructor, getters named like the fields (paidOn(),
not getPaidOn()), plus equals, hashCode, and toString. And since records are immutable, their fields can’t be
reassigned after creation.
 */
public final class BillDtos {

    private BillDtos() {
    }

    public record BillRequest(
            //@NotBlank means not null, not empty, and not just spaces
            //@Size(max = 100) limits the text length
            @NotBlank @Size(max = 100) String name,
            //@NotNull means the field must be present
            //@Positive means greater than zero
            //@Digits(integer = 10, fraction = 2) allows at most 10 digits before the decimal point and 2 after,
            // matching the database column
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotNull LocalDate dueDate,
            @NotNull RepeatRule repeatRule) {
    }

    public record BillResponse(
            Long id,
            String name,
            BigDecimal amount,
            LocalDate dueDate,
            RepeatRule repeatRule,
            boolean active,
            BillStatus status) {
    }

    public record PaymentResponse(Long id, LocalDate paidOn, BigDecimal amount) {
    }
}
