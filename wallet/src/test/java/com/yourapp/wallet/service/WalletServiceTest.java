package com.yourapp.wallet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.lenient;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yourapp.wallet.entity.Wallet;
import com.yourapp.wallet.repository.TransactionRepository;
import com.yourapp.wallet.repository.WalletRepository;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    
    @Mock WalletRepository walletRepository;
    @Mock TransactionRepository transactionRepository;
    @InjectMocks WalletService walletService;

    private Wallet wallet(Long id, String balance){
        Wallet w = new Wallet();
        w.setId(id);
        w.setBalance(new BigDecimal(balance));
        return  w;
    }

    @Test
    void transferGoesToTheRequestedWallet(){
        // Arrange
        Wallet a = wallet(1L, "1000");
        Wallet b = wallet(2L, "0"); // เจ้าของคือ user เลข 3
        Wallet c = wallet(3L, "0"); // กระเป๋าเลข 3
        lenient().when(walletRepository.findByUserIdWithLock(1L)).thenReturn(Optional.of(a));
        lenient().when(walletRepository.findByUserIdWithLock(3L)).thenReturn(Optional.of(b));
        lenient().when(walletRepository.fintByIdWithLock(3L)).thenReturn(Optional.of(c));

        // Act
        walletService.transferMoney(1L, 3L, new BigDecimal("300"));


        // Assert
        assertEquals(new BigDecimal("700"), a.getBalance());
        assertEquals(new BigDecimal("0"), b.getBalance());
        assertEquals(new BigDecimal("300"), c.getBalance());
    }
}
