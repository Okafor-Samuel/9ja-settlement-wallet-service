package com.fintech.wallet.walletservice.dto.request;

import com.fintech.wallet.walletservice.model.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class TransactionRequest {
    @NotNull
    private Long walletId;
    @Positive
    private Long amount;
    @NotNull
    private TransactionType type;
    @NotBlank
    private String idempotencyKey;
}
