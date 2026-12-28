package com.coreconcepts.payment;

public class PaymentNotFoundException extends RuntimeException {

    public PaymentNotFoundException(long id) {
        super("Payment " + id + " not found");
    }
}
