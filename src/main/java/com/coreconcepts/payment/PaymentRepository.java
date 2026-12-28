package com.coreconcepts.payment;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data creates the implementation (save, findAll, findById). */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
