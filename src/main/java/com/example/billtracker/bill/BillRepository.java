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
public interface BillRepository extends JpaRepository<Bill, Long> {

    // Spring Data builds the SQL from the method name.
    List<Bill> findByActiveTrueOrderByDueDateAsc();
}
