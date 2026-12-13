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
public final class BillDtos {

    private BillDtos() {
    }

    public record BillRequest(
            @NotBlank @Size(max = 100) String name,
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
