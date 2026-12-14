package com.example.billtracker.bill;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
/*
t’s an interface with no code inside, and you never write an implementation. Spring creates one when
the app starts.
JpaRepository<Bill, Long> means “a repository for Bill objects whose id is a Long.” You get these
methods for free: save, findById, findAll, delete, count, and more.
The method name is the query. Spring reads findByActiveTrueOrderByDueDateAsc as: find by active = true,
 order by dueDate ascending. In SQL that is WHERE active = true ORDER BY due_date ASC. If you misspell
  a field name, the app refuses to start, which catches the mistake early.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /*
    Bill_Id: the underscore means “go into the bill field and look at its id.” It’s how you query
    through a relationship.
...OrderByPaidOnDescIdDesc sorts by payment date newest-first, and when two payments share a date,
the later-saved one comes first.
deleteByBill_Id removes all payments for a bill. We call it before deleting the bill, because the
 database won’t let you delete a bill that payments still point to.
     */
    List<Payment> findByBill_IdOrderByPaidOnDescIdDesc(Long billId);

    void deleteByBill_Id(Long billId);
}
