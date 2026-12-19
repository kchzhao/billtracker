package com.example.billtracker.income;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findByUserId(Long userId);

    // Looks up an income ONLY if it belongs to this user.
    Optional<Income> findByIdAndUserId(Long id, Long userId);
}
