package com.payment.payment_gateway.model;

import com.payment.payment_gateway.domain.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
@Entity
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long amount;
    private String currency;
    private String method;
    private String description;


    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private String username;
    private LocalDateTime createdAt;
}