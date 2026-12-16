package com.example.billtracker.bill;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findByUserIdAndActiveTrueOrderByDueDateAsc(Long userId);

    // Looks up a bill ONLY if it belongs to this user.
    Optional<Bill> findByIdAndUserId(Long id, Long userId);
}