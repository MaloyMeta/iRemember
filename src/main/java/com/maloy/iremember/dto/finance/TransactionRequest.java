package com.maloy.iremember.dto.finance;

import com.maloy.iremember.enums.finance.TransactionStatus;
import com.maloy.iremember.enums.finance.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionRequest(
        @Positive @NotNull BigDecimal amount,
        @NotNull TransactionType type,
        @NotNull TransactionStatus status,
        String description
) {
}
