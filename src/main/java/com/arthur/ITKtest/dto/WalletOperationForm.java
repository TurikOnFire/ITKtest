package com.arthur.ITKtest.dto;



import jakarta.validation.constraints.DecimalMin;
import org.antlr.v4.runtime.misc.NotNull;

import java.math.BigDecimal;

public class WalletOperationForm {

    @NotNull
    private OperationType operationType;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    public OperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

