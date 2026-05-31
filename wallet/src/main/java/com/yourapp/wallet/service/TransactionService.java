package com.yourapp.wallet.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.yourapp.wallet.entity.Transaction;
import com.yourapp.wallet.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;


@Service
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WalletService walletService;

    public Page<Transaction> getTransactionHistory(Long userId, int page, int size){

        // หา WalletID ของ User ก่อน
        Long walletId = walletService.getWalletByUserId(userId).getId();

        // สร้าง Pageable
        Pageable pageable = PageRequest.of(page, size);

        // ดึงข้อมูลแบบแบ่งหน้า
        return transactionRepository.findByWalletId(walletId, pageable);
    }
}
