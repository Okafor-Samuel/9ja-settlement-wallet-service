package com.fintech.wallet.walletservice.model.entity;

import com.fintech.wallet.walletservice.model.enums.Currency;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "wallets")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Wallet extends BaseEntity {

    @Column(nullable = false)
    private Long balance;

    @Column(nullable = false)
    private String walletName;

    @Column(nullable = false, unique = true)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currency currency;

}
