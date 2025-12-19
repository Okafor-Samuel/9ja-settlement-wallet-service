package com.fintech.wallet.walletservice.dto.response;

import com.fintech.wallet.walletservice.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponse {
    private Long id;
    private Long walletId;
    private Long amount;
    private TransactionType transactionType;
    private String idempotencyKey;
    private Long newBalance;
    private LocalDateTime createdAt;
}
