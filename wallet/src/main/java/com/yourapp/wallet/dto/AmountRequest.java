package com.yourapp.wallet.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AmountRequest {
    private BigDecimal amount;
}
