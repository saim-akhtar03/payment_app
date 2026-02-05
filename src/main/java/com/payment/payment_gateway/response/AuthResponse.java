package com.payment.payment_gateway.response;

import lombok.Data;

@Data
public class AuthResponse {
    private String jwt;
    private String message;

}
