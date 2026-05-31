package com.yourapp.wallet.controller;

import com.yourapp.wallet.entity.Transaction;
import com.yourapp.wallet.security.CustomUserDetails;
import com.yourapp.wallet.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;

    @GetMapping("/history")
    public ResponseEntity<Page<Transaction>> getHistory(
        @AuthenticationPrincipal CustomUserDetails userDetails, //ดึง User ที่ Login จาก JWT
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ){
        Page<Transaction> history = transactionService.getTransactionHistory(userDetails.getId(), page, size);
        return ResponseEntity.ok(history);
    }
}
