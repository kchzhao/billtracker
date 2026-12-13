package com.example.billtracker.bill;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BillRepository extends JpaRepository<Bill, Long> {

    // Spring Data builds the SQL from the method name.
    List<Bill> findByActiveTrueOrderByDueDateAsc();
}
