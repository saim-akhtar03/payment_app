package com.payment.payment_gateway.request;

import com.payment.payment_gateway.domain.PaymentStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
public class PaymentRequest {
    private Long amount;
    private String currency;
    private String method;
    private String description;
}
