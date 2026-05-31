package com.yourapp.wallet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yourapp.wallet.dto.LoginRequest;
import com.yourapp.wallet.dto.RegisterRequest;
import com.yourapp.wallet.dto.TokenResponse;
import com.yourapp.wallet.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")

public class AuthController {
    private final AuthService authService;
    
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest req){
        authService.register(req);
        return ResponseEntity.ok("สมัครสมาชิกสำเร็จ");
    } 

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody  LoginRequest req){
        return ResponseEntity.ok(authService.login(req));
    }
}
