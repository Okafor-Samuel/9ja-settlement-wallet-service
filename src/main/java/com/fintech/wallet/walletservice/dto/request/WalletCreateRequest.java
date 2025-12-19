package com.fintech.wallet.walletservice.dto.request;

import com.fintech.wallet.walletservice.model.enums.Currency;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WalletCreateRequest {
    @NotBlank(message = "Wallet name is required")
    private String walletName;

    private Currency currency = Currency.NGN;
}
