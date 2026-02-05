package com.payment.payment_gateway.service;


import com.payment.payment_gateway.model.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface UserDetailsService {
    public UserDetails loadUserByUsername(String username);
    public User addUser(String username, String rawPassword, String email);
    public boolean verifyUser(String email, String otp);
}