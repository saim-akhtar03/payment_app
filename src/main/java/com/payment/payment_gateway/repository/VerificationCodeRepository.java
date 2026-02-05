package com.payment.payment_gateway.repository;

import com.payment.payment_gateway.model.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode,String> {
     VerificationCode findByEmail(String email);
}
