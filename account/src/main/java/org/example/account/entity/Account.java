package org.example.account.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.account.enums.AccountStatus;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(
    name = "accounts",
    indexes = {
        @Index(name = "idx_accounts_user_id", columnList = "user_id")
    }
)
public class Account extends BaseEntity {

    @Column(nullable = false, updatable = false, name = "user_id")
    private String userId;

    @Column(nullable = false, updatable = false, name = "owner_type")
    private String ownerType;

    @Column(nullable = false, updatable = false, unique = true, name = "account_number")
    private String accountNumber;

    @Column(nullable = false, updatable = false)
    private String currency;

    @Column(nullable = false, name = "available_balance", precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(nullable = false, name = "reserved_balance", precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal reservedBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE;

    public BigDecimal getTotalBalance() {
        BigDecimal available = this.availableBalance != null ? this.availableBalance : BigDecimal.ZERO;
        BigDecimal reserved = this.reservedBalance != null ? this.reservedBalance : BigDecimal.ZERO;
        return available.add(reserved);
    }
}

