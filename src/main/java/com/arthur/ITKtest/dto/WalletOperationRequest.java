package com.arthur.ITKtest.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletOperationRequest(
        UUID walletId,
        OperationType operationType,
        BigDecimal amount
) {}

