package com.payment.payment_gateway.controller;

import com.payment.payment_gateway.domain.PaymentStatus;
import com.payment.payment_gateway.model.Payment;
import com.payment.payment_gateway.request.PaymentRequest;
import com.payment.payment_gateway.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<?> initiate(
            @RequestBody PaymentRequest request,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                paymentService.initiatePayment(
                        request.getAmount(),
                        request.getCurrency(),
                        request.getMethod(),
                        request.getDescription(),
                        auth.getName()
                )
        );
    }

    @PostMapping("/process/{paymentId}")
    public ResponseEntity<Payment> process(
            @PathVariable Long paymentId
    ) {
        return ResponseEntity.ok(
                paymentService.processPayment(paymentId)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<Payment>> myPayments(
            Authentication auth
    )
    {
        return ResponseEntity.ok(
                paymentService.getUserPayments(auth.getName())
        );
    }


}

