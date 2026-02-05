package com.payment.payment_gateway.controller;

import com.payment.payment_gateway.config.JwtUtil;
import com.payment.payment_gateway.model.User;
import com.payment.payment_gateway.model.VerificationCode;
import com.payment.payment_gateway.repository.UserRepository;
import com.payment.payment_gateway.service.impl.CustomUserDetailsService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {

        Optional<User> optionalUser =
                userRepository.findByUsername(request.getUsername());

        if (optionalUser.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }

        User user = optionalUser.get();

        if (!user.is_verified()) {
            return ResponseEntity.badRequest().body("User is not verified");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        String token = jwtUtil.generateToken(request.getUsername());

        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        User email_user=userRepository.findByEmail(request.getEmail());
        boolean is_verified=false;
        if(email_user!=null) {
             is_verified = email_user.is_verified();
        }

        if (userRepository.findByUsername(request.getUsername()).isPresent() &&is_verified) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("User already exists");
        }
        if (userRepository.findByEmail(request.getEmail())!=null&&is_verified) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("User already exists with email "+request.getEmail());
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User newUser = userDetailsService.addUser(
                request.getUsername(),
                encodedPassword,
                request.getEmail()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(newUser);
    }

    @PostMapping("/verify")
    public String registerUser(@RequestBody VerificationCode request) {
       String otp=request.getOtp();
       String email=request.getEmail();
       boolean is_otp_correct=userDetailsService.verifyUser(email,otp);


       if(is_otp_correct) {
           return "User registered successfully!";
       }
       else{
           return "Incorrect Otp";
       }
    }


}
@Getter
@Setter
class RegisterRequest {
    private String username;
    private String password;
    private String email;
    // getters and setters
}

@Getter
@Setter
class AuthRequest {
    private String username;
    private String password;
}

@Getter @AllArgsConstructor
class AuthResponse {
    private String token;
}