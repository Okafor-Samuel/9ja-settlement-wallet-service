package com.fintech.wallet.walletservice.dto.response;

import com.fintech.wallet.walletservice.model.enums.Currency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WalletResponse {
    private Long id;
    private Long balance;
    private String walletName;
    private String accountNumber;
    private Currency currency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
