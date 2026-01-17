package com.example.wallet.service;

import com.example.wallet.entity.Wallet;
import com.example.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository repository;

    @Transactional
    public void processOperation(UUID id, String type, BigDecimal amount) {
        Wallet wallet = repository.findByIdForUpdate(id)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if ("WITHDRAW".equalsIgnoreCase(type)) {
            if (wallet.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds");
            }
            wallet.setBalance(wallet.getBalance().subtract(amount));
        } else if ("DEPOSIT".equalsIgnoreCase(type)) {
            wallet.setBalance(wallet.getBalance().add(amount));
        } else {
            throw new RuntimeException("Invalid operation type");
        }
        repository.save(wallet);
    }

    public BigDecimal getBalance(UUID id) {
        return repository.findById(id)
                .map(Wallet::getBalance)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }
}