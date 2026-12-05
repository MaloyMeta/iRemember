package com.maloy.iremember.dto.finance;

import com.maloy.iremember.enums.finance.TransactionStatus;
import com.maloy.iremember.enums.finance.TransactionType;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransactionUpdateRequest(
        @Positive BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        String description
) {
}
