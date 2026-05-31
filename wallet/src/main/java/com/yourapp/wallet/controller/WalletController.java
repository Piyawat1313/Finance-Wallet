package com.yourapp.wallet.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yourapp.wallet.dto.AmountRequest;
import com.yourapp.wallet.dto.TransferRequest;
import com.yourapp.wallet.entity.Wallet;
import com.yourapp.wallet.security.CustomUserDetails;
import com.yourapp.wallet.service.WalletService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class WalletController {

    private final WalletService walletService;

    //GET /api/wallets/me ตวจสอบยอดเงินปัจจุบัน
    @GetMapping("/me")
    public ResponseEntity<Wallet> getMyWallet(@AuthenticationPrincipal CustomUserDetails userDetails){
        return ResponseEntity.ok(walletService.getWalletByUserId(userDetails.getId()));
    }


    //POST /api/wallets/deposit
    @PostMapping("/deposit")
    public ResponseEntity<String> deposit(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody AmountRequest req){
        walletService.deposit(userDetails.getId(), req.getAmount());
        return ResponseEntity.ok("ฝากเงินสำเร็จ");
    } 


    // POST /api/wallets/transfer
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody TransferRequest req){
        walletService.transferMoney(userDetails.getId(), req.getToWalletId(), req.getAmount());

        return ResponseEntity.ok("โอนเงินสำเร็จ");
    }


    // POST /api/wallets/withdraw
    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody AmountRequest req){
        walletService.widthdraw(userDetails.getId(), req.getAmount());
        return ResponseEntity.ok("ถอนเงินสำเร็จ");
    }
}
