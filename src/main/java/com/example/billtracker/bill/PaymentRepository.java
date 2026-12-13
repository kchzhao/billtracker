package com.example.billtracker.bill;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBill_IdOrderByPaidOnDescIdDesc(Long billId);

    void deleteByBill_Id(Long billId);
}
