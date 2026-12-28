package com.yourapp.wallet.service;

import java.math.BigDecimal;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.yourapp.wallet.dto.LoginRequest;
import com.yourapp.wallet.dto.RegisterRequest;
import com.yourapp.wallet.dto.TokenResponse;
import com.yourapp.wallet.entity.User;
import com.yourapp.wallet.entity.Wallet;
import com.yourapp.wallet.repository.UserRepository;
import com.yourapp.wallet.repository.WalletRepository;
import com.yourapp.wallet.security.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class AuthService {
    

    private final UserRepository userRepo;
    private final WalletRepository walletRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;


    // method Register
    @Transactional
    public void register(RegisterRequest req){
        
        // username ซ้ำหรือไม่
        if(userRepo.existsByUsername(req.getUsername())){
            throw new RuntimeException("Username มีคนใช้แล้ว");
        }

        // สร้าง User +  การเข้ารหัสผ่าน
        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRole("ROLE_USER");
        userRepo.save(user);


        // สร้าง wallet ให้ user อัตโนมัติ
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCurrency("THB");
        walletRepo.save(wallet);
    }


    // ส่ง Token กลับไป
     public TokenResponse login(LoginRequest req){

        // หา User จาก username
        User user = userRepo.findByUsername(req.getUsername())
        .orElseThrow(() -> new RuntimeException("ไม่พบ User"));


        // ตรวจรหัสผ่าน
        if(!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())){
            throw new RuntimeException("รหัสผ่านไม่ถูกต้อง");
        }

        // สร้าง Token แล้วส่งกลับ
        String token = jwtUtil.generateToken(user.getUsername());
        return new TokenResponse(token);

     }


}
