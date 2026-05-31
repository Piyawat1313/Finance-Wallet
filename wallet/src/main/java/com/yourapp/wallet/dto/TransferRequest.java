package com.yourapp.wallet.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class TransferRequest {
    private Long toWalletId;
    private BigDecimal amount;
}
