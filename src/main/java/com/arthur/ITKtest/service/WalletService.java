package com.arthur.ITKtest.service;

import com.arthur.ITKtest.dto.OperationType;
import com.arthur.ITKtest.dto.WalletOperationRequest;
import com.arthur.ITKtest.entity.Wallet;
import com.arthur.ITKtest.exception.InsufficientFundsException;
import com.arthur.ITKtest.exception.InvalidAmountException;
import com.arthur.ITKtest.exception.WalletNotFoundException;
import com.arthur.ITKtest.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository repository;

    public List<Wallet> getAllWallets() {
        List<Wallet> wallets = repository.findAll();
        System.out.println("Loaded wallets: " + wallets);
        return wallets;
    }


    @Transactional
    public void operate(WalletOperationRequest request) {
        Wallet wallet = repository.findById(request.walletId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if ("DEPOSIT".equalsIgnoreCase(String.valueOf(request.operationType()))) {
            wallet.setBalance(wallet.getBalance().add(request.amount()));
        } else if ("WITHDRAW".equalsIgnoreCase(String.valueOf(request.operationType()))) {
            if (wallet.getBalance().compareTo(request.amount()) < 0) {
                throw new RuntimeException("Not enough balance");
            }
            wallet.setBalance(wallet.getBalance().subtract(request.amount()));
        } else {
            throw new RuntimeException("Unknown operation type");
        }

        repository.save(wallet);
    }

    @Transactional
    public BigDecimal getBalance(UUID id) {
        return repository.findById(id)
                .orElseThrow(WalletNotFoundException::new)
                .getBalance();
    }
}
