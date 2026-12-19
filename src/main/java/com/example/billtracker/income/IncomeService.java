package com.example.billtracker.income;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billtracker.bill.NotFoundException;
import com.example.billtracker.bill.Schedule;
import com.example.billtracker.income.IncomeDtos.IncomeRequest;
import com.example.billtracker.income.IncomeDtos.IncomeResponse;

@Service
@Transactional
public class IncomeService {

    private final IncomeRepository incomes;
    private final Clock clock;

    public IncomeService(IncomeRepository incomes, Clock clock) {
        this.incomes = incomes;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> list(Long userId) {
        LocalDate today = LocalDate.now(clock);
        return incomes.findByUserId(userId).stream()
                .map(i -> toResponse(i, today))
                .sorted(Comparator.comparing(IncomeResponse::nextPayDate))
                .toList();
    }

    public IncomeResponse create(Long userId, IncomeRequest request) {
        Income income = new Income(userId, request.name(), request.amount(), request.nextDate(), request.repeatRule());
        return toResponse(incomes.save(income), LocalDate.now(clock));
    }

    public void delete(Long userId, Long id) {
        // Someone else's income looks exactly like one that doesn't exist (404, not 403).
        Income income = incomes.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Income " + id + " not found"));
        incomes.delete(income);
    }

    private static IncomeResponse toResponse(Income i, LocalDate today) {
        LocalDate next = Schedule.nextOnOrAfter(i.getNextDate(), i.getRepeatRule(), i.getAnchorDay(), today);
        return new IncomeResponse(i.getId(), i.getName(), i.getAmount(), next, i.getRepeatRule());
    }
}
