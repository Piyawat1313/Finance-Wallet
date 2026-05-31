package com.yourapp.wallet.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.yourapp.wallet.entity.Wallet;

import jakarta.persistence.LockModeType;


public interface WalletRepository extends JpaRepository<Wallet, Long>{
    
    Optional<Wallet> findByUserId(Long userId);

    // ใช้ตอน deposit / withdraw / transfer เท่านั้น
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.user.id = :userId")
    Optional<Wallet> findByUserIdWithLock(@Param("userId") Long userId);

    // ส่วนนี้ใช้ตอน transfer ฝั่งผู้รับ 
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.id = :id")
    Optional<Wallet> fintByIdWithLock(@Param("id") long id);
}
