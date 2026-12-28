package com.coreconcepts.payment;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints of the service. */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Payment> pay(@Valid @RequestBody PaymentRequest request) {
        Payment payment = service.pay(request);
        return ResponseEntity.created(URI.create("/api/payments/" + payment.getId())).body(payment);
    }

    @GetMapping
    public List<Payment> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Payment get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/refund")
    public Payment refund(@PathVariable long id) {
        return service.refund(id);
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ProblemDetail notFound(PaymentNotFoundException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler(PaymentAlreadyRefundedException.class)
    public ProblemDetail alreadyRefunded(PaymentAlreadyRefundedException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }
}
