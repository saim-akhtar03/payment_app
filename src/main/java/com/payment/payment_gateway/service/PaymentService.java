package com.payment.payment_gateway.service;

import com.payment.payment_gateway.domain.PaymentStatus;
import com.payment.payment_gateway.model.Payment;

import java.util.List;

public interface PaymentService {
    public Payment initiatePayment(
            Long amount,
            String currency,
            String method,
            String description,
            String username
    );
    public Payment processPayment(Long paymentId);
    public List<Payment> getUserPayments(String username);
}
