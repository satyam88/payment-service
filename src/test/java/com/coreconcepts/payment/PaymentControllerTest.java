package com.coreconcepts.payment;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PaymentRepository repository;

    @BeforeEach
    void emptyTable() {
        repository.deleteAll();
    }

    @Test
    void paySavesThePayment() throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId": 1, "amount": 499.50, "currency": "INR", "method": "UPI"}"""))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.amount").value(499.50))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        """
        {"orderId": 1, "amount": 0, "currency": "INR", "method": "UPI"}""",
        """
        {"orderId": 1, "amount": 10.999, "currency": "INR", "method": "UPI"}""",
        """
        {"orderId": 1, "amount": 10, "currency": "rupees", "method": "UPI"}""",
        """
        {"orderId": 1, "amount": 10, "currency": "INR", "method": "CASH"}""",
        """
        {"amount": 10, "currency": "INR", "method": "UPI"}"""
    })
    void payRejectsInvalidData(String body) throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getReturnsOnePayment() throws Exception {
        mvc.perform(get("/api/payments/{id}", savedPayment().getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(7));
    }

    @Test
    void unknownPaymentIsNotFound() throws Exception {
        mvc.perform(get("/api/payments/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Payment 999999 not found"));
    }

    @Test
    void refundWorksOnlyOnce() throws Exception {
        long id = savedPayment().getId();

        mvc.perform(post("/api/payments/{id}/refund", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REFUNDED"));
        mvc.perform(get("/api/payments/{id}", id))
                .andExpect(jsonPath("$.status").value("REFUNDED"));
        mvc.perform(post("/api/payments/{id}/refund", id))
                .andExpect(status().isConflict());
    }

    @Test
    void infoShowsTheVersion() throws Exception {
        mvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.version").isNotEmpty());
    }

    private Payment savedPayment() {
        return repository.save(new Payment(7L, new BigDecimal("250.00"), "INR", PaymentMethod.CARD));
    }
}
