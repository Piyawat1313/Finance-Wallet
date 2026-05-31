package com.yourapp.wallet.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.yourapp.wallet.entity.Transaction;
import org.springframework.data.domain.Page;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>{
    
    // ค้นหาธุรกรรมทั้งหมดที่กระเป๋าเงินนี้เป็นผู้โอน
    @Query("SELECT t FROM Transaction t WHERE t.fromWalletId = :walletId OR t.toWalletId = :walletId ORDER BY t.createdAt DESC")
    Page<Transaction> findByWalletId(@Param("walletId") Long walletId, Pageable pageable);

}
