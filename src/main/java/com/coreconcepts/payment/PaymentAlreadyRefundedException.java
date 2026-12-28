package com.coreconcepts.payment;

public class PaymentAlreadyRefundedException extends RuntimeException {

    public PaymentAlreadyRefundedException(Long id) {
        super("Payment " + id + " is already refunded");
    }
}
