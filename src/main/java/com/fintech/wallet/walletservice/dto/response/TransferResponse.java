package com.fintech.wallet.walletservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransferResponse {
    private Long transactionId;
    private Long senderWalletId;
    private Long receiverWalletId;
    private Long amount;
    private Long senderNewBalance;
    private Long receiverNewBalance;
    private String idempotencyKey;
    private LocalDateTime createdAt;
}
