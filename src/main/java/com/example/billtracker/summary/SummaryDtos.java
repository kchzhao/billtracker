package com.example.billtracker.summary;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public final class SummaryDtos {

    private SummaryDtos() {
    }

    // The balance may be negative (an overdrawn account), so there is no @Positive here.
    public record BalanceRequest(@NotNull @Digits(integer = 10, fraction = 2) BigDecimal balance) {
    }

    // The last four fields are null when the user has not added any income yet.
    public record SummaryResponse(
            BigDecimal balance,
            LocalDate nextPayday,
            Integer billsBeforePayday,
            BigDecimal billsTotal,
            BigDecimal safeToSpend) {
    }
}
