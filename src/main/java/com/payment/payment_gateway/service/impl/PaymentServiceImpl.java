package com.payment.payment_gateway.service.impl;

import com.payment.payment_gateway.domain.PaymentStatus;
import com.payment.payment_gateway.model.Payment;
import com.payment.payment_gateway.repository.PaymentRepository;

import com.payment.payment_gateway.service.PaymentService;
import jakarta.persistence.Table;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    @Override
    public Payment initiatePayment(
            Long amount,
            String currency,
            String method,
            String description,
            String username
    ) {
        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setMethod(method);
        payment.setDescription(description);
        payment.setStatus(PaymentStatus.INITIATED);
        payment.setUsername(username);
        payment.setCreatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);

    }
    @Override

    public Payment processPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

       try{
           payment.setStatus(PaymentStatus.SUCCESS);
       } catch (Exception e) {
           payment.setStatus(PaymentStatus.FAILED);
           throw new RuntimeException(e);
       }

        return paymentRepository.save(payment);
    }
    @Override

    public List<Payment> getUserPayments(String username) {
        List<Payment> payments= paymentRepository.findByUsername(username);
        return payments;
    }

    public PaymentStatus getStatus(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"))
                .getStatus();
    }
}
