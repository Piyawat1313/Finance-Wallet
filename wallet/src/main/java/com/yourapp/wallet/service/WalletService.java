package com.yourapp.wallet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.yourapp.wallet.entity.Transaction;
import com.yourapp.wallet.entity.Wallet;
import com.yourapp.wallet.enums.TransactionType;
import com.yourapp.wallet.enums.TransactionStatus;
import com.yourapp.wallet.repository.TransactionRepository;
import com.yourapp.wallet.repository.WalletRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository){
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    // API ตรวจสอบยอดเงิน
    public Wallet getWalletByUserId(Long userId){
        return walletRepository.findByUserId(userId).orElseThrow(() -> new RuntimeException("ไม่พบกระเป๋าเงินของผู้ใช้นี้"));
    }


    // ฝากเงิน
    @Transactional
    public void deposit(Long userId, BigDecimal amount){
        if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("ยอดเงินฝากต้องมากกว่า 0");


        Wallet wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(() -> new RuntimeException("ไม่พบกระเป๋าเงิน"));

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        saveTransaction(null, wallet.getId(), amount, TransactionType.DEPOSIT);
        log.info("ฝากเงินสำเร็จ: userId={} amount={}", userId, amount);
    }


    // ถอนเงิน
    @Transactional
    public void widthdraw(Long userId, BigDecimal amount){

        if(amount.compareTo(BigDecimal.ZERO) <= 0)throw new IllegalArgumentException("ยอดถอนต้องมากกว่า 0");

        Wallet wallet = walletRepository.findByUserIdWithLock(userId).orElseThrow(() -> new RuntimeException("ไม่พบกระเป๋าเงิน"));

        if(wallet.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("ยอดเงินไม่เพียงพอ");

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);

        saveTransaction(wallet.getId(), null, amount, TransactionType.WITHDRAW);
        log.info("ถอนเงินสำเร็จ: userId={} amount={}", userId, amount);
        
    }


    // โอนเงิน
    @Transactional
    public void transferMoney(Long fromUserId, Long toWalletId, BigDecimal amount){

        log.info("Initiating transfer: User ID {} is transferring {} to Wallet ID {}", fromUserId, amount, toWalletId);

        if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("ยอดโอนต้องมากกว่า 0");

        Wallet fromWallet = walletRepository.findByUserIdWithLock(fromUserId).orElseThrow(() -> new RuntimeException("ไม่พบกระเป๋าเงินผู้โอน"));

        if(fromWallet.getId().equals(toWalletId)) throw new IllegalArgumentException("ไม่สามารถโอนเงินปลายทางได้");

        Wallet toWallet = walletRepository.findByUserIdWithLock(toWalletId).orElseThrow(() -> new RuntimeException("ไม่พบกระเป๋าเงินปลายทาง"));

        if(fromWallet.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("ยอดเงินไม่เพียงพอ");

        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        toWallet.setBalance(toWallet.getBalance().add(amount));
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        saveTransaction(fromWallet.getId(), toWalletId, amount, TransactionType.TRANSFER);
        log.info("โอนเงินสำเร็จ: from walletId={} to walletId={} amount={}", fromWallet.getId(), toWalletId, amount);
    }

    
    // บันทึก Transaction 
    private void saveTransaction(Long fromWalletId, Long toWalletId, BigDecimal amount, TransactionType type){

        Transaction tx = Transaction.builder().fromWalletId(fromWalletId).toWalletId(toWalletId).amount(amount).type(type).status(TransactionStatus.SUCCESS).createdAt(LocalDateTime.now()).build();
        
        transactionRepository.save(tx);
    }


}

