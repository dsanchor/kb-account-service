package com.example.bank.account.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bank_accounts")
public class Account {
    public enum Status { OPEN, BLOCKED, CLOSED }
    @Id @Column(length = 40) private String id;
    @Column(nullable = false, length = 40) private String customerId;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal balance;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status;
    @Column(nullable = false, updatable = false) private Instant openedAt;
    @Version private long version;

    protected Account() {}
    public Account(String id, String customerId, String currency, BigDecimal openingBalance) {
        this.id = id; this.customerId = customerId; this.currency = currency;
        this.balance = openingBalance; this.status = Status.OPEN; this.openedAt = Instant.now();
    }

    public void apply(AccountMovement.Direction direction, BigDecimal amount) {
        if (status != Status.OPEN) throw new IllegalStateException("Account is not open");
        BigDecimal next = direction == AccountMovement.Direction.DEBIT ? balance.subtract(amount) : balance.add(amount);
        if (next.signum() < 0) throw new IllegalStateException("Insufficient funds");
        balance = next;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getCurrency() { return currency; }
    public BigDecimal getBalance() { return balance; }
    public Status getStatus() { return status; }
    public Instant getOpenedAt() { return openedAt; }
    public long getVersion() { return version; }
}
