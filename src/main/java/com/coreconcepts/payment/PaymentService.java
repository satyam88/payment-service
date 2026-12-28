package com.coreconcepts.payment;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic, between the REST layer and the database.
 * Training demo: no real money moves. A real service would call a payment gateway here.
 */
@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Payment pay(PaymentRequest request) {
        return repository.save(new Payment(
                request.orderId(), request.amount(), request.currency(), request.method()));
    }

    public List<Payment> findAll() {
        return repository.findAll();
    }

    public Payment get(long id) {
        return repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
    }

    @Transactional
    public Payment refund(long id) {
        Payment payment = get(id);
        payment.refund();
        return payment;
    }
}
