package com.example.billtracker.summary;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billtracker.auth.User;
import com.example.billtracker.auth.UserRepository;
import com.example.billtracker.bill.BillRepository;
import com.example.billtracker.bill.NotFoundException;
import com.example.billtracker.bill.Schedule;
import com.example.billtracker.income.IncomeRepository;
import com.example.billtracker.summary.SafeToSpend.BillInfo;
import com.example.billtracker.summary.SafeToSpend.Result;
import com.example.billtracker.summary.SummaryDtos.SummaryResponse;

@Service
@Transactional(readOnly = true)
public class SummaryService {

    private final UserRepository users;
    private final BillRepository bills;
    private final IncomeRepository incomes;
    private final Clock clock;

    public SummaryService(UserRepository users, BillRepository bills, IncomeRepository incomes, Clock clock) {
        this.users = users;
        this.bills = bills;
        this.incomes = incomes;
        this.clock = clock;
    }

    public SummaryResponse summary(Long userId) {
        User user = findUser(userId);
        LocalDate today = LocalDate.now(clock);

        Optional<LocalDate> payday = nextPayday(userId, today);
        if (payday.isEmpty()) {
            return new SummaryResponse(user.getBalance(), null, null, null, null);
        }

        List<BillInfo> infos = bills.findByUserIdAndActiveTrueOrderByDueDateAsc(userId).stream()
                .map(b -> new BillInfo(b.getDueDate(), b.getRepeatRule(), b.getAnchorDay(), b.getAmount()))
                .toList();
        Result result = SafeToSpend.calculate(user.getBalance(), payday.get(), infos);

        return new SummaryResponse(
                user.getBalance(), payday.get(), result.billsCount(), result.billsTotal(), result.safeToSpend());
    }

    @Transactional
    public SummaryResponse setBalance(Long userId, BigDecimal balance) {
        findUser(userId).setBalance(balance);
        return summary(userId);
    }

    // The next payday is the first pay date AFTER today. If today is payday, we assume that
    // money is already in the balance the user typed in, which is the cautious choice.
    private Optional<LocalDate> nextPayday(Long userId, LocalDate today) {
        LocalDate tomorrow = today.plusDays(1);
        return incomes.findByUserId(userId).stream()
                .map(i -> Schedule.nextOnOrAfter(i.getNextDate(), i.getRepeatRule(), i.getAnchorDay(), tomorrow))
                .filter(date -> !date.isBefore(tomorrow)) // ignore one-time incomes that are in the past
                .min(Comparator.naturalOrder());
    }

    private User findUser(Long userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
