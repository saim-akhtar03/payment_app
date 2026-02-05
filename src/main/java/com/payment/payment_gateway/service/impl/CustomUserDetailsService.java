package com.payment.payment_gateway.service.impl;

import com.payment.payment_gateway.model.User;
import com.payment.payment_gateway.model.VerificationCode;
import com.payment.payment_gateway.repository.UserRepository;
import com.payment.payment_gateway.repository.VerificationCodeRepository;
import com.payment.payment_gateway.service.EmailService;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.payment.payment_gateway.util.OtpUtil;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private  OtpUtil otpUtil;
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .build();
    }

    public User addUser(String username, String rawPassword,String email) {
        User email_user=userRepository.findByEmail(email);
        VerificationCode verification_code=verificationCodeRepository.findByEmail(email);
        if(email_user!=null){
            userRepository.delete(email_user);

        }
        if(verification_code!=null){
            verificationCodeRepository.delete(verification_code);
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("User already exists");
        }
        String otp= OtpUtil.generateOtp();

        VerificationCode verificationCode=new VerificationCode();
        verificationCode.setOtp(otp);
        verificationCode.setEmail(email);

        verificationCodeRepository.save(verificationCode);
        String subject="Account Verification otp";
        String text ="your verification otp is- "+otp;
        try {
            emailService.senderVerificationOtpEmail(email,otp,subject,text);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
        User user = User.builder()
                .username(username)
                .password(rawPassword)
                .email(email)
                .build();

        return userRepository.save(user);
    }


    public boolean verifyUser(String email, String otp) {
       VerificationCode verificationCode= verificationCodeRepository.findByEmail(email);

       String saved_otp=verificationCode.getOtp();
       User saved_user=userRepository.findByEmail(email);
       if(otp.equals(saved_otp)) {
           saved_user.set_verified(true);
           userRepository.save(saved_user);
           return true;
       }
return false;
    }

}