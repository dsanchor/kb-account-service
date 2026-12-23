package com.example.bank.account.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "account_movements")
public class AccountMovement {
    public enum Direction { DEBIT, CREDIT }
    @Id @Column(length = 80) private String operationId;
    @Column(nullable = false, length = 40) private String accountId;
    @Column(nullable = false, length = 40) private String customerId;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Direction direction;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal balanceAfter;
    @Column(nullable = false) private Instant bookedAt;

    protected AccountMovement() {}
    public AccountMovement(String operationId, Account account, Direction direction, BigDecimal amount) {
        this.operationId = operationId; this.accountId = account.getId(); this.customerId = account.getCustomerId();
        this.direction = direction; this.amount = amount; this.balanceAfter = account.getBalance(); this.bookedAt = Instant.now();
    }
    public String getOperationId() { return operationId; }
    public String getAccountId() { return accountId; }
    public String getCustomerId() { return customerId; }
    public Direction getDirection() { return direction; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public Instant getBookedAt() { return bookedAt; }
}
