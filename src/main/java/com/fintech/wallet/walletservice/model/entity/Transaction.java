package com.fintech.wallet.walletservice.model.entity;

import com.fintech.wallet.walletservice.model.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "transactions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"idempotencyKey"})
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Transaction extends BaseEntity {

    private Long walletId;
    private Long amount;
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;
}
