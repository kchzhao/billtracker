package com.example.billtracker.income;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.billtracker.bill.RepeatRule;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class IncomeDtos {

    private IncomeDtos() {
    }

    public record IncomeRequest(
            @NotBlank @Size(max = 100) String name,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotNull LocalDate nextDate,
            @NotNull RepeatRule repeatRule) {
    }

    // nextPayDate is the next date this income arrives (today or later), worked out from the schedule.
    public record IncomeResponse(
            Long id,
            String name,
            BigDecimal amount,
            LocalDate nextPayDate,
            RepeatRule repeatRule) {
    }
}
