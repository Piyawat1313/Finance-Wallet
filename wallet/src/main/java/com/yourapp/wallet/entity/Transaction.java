package com.yourapp.wallet.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.GenerationType;
import com.yourapp.wallet.enums.TransactionType;
import com.yourapp.wallet.enums.TransactionStatus;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long fromWalletId;
    private Long toWalletId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private  TransactionType type;

    @Enumerated(EnumType.STRING)
    private  TransactionStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime  createdAt;

    // set time อัตโนมัติตอน save 
    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }

}
