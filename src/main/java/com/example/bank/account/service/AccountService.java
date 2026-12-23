package com.example.bank.account.service;

import com.example.bank.account.domain.Account;
import com.example.bank.account.domain.AccountMovement;
import com.example.bank.account.repository.AccountRepository;
import com.example.bank.account.repository.MovementRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final MovementRepository movements;
    public AccountService(AccountRepository accounts, MovementRepository movements) {
        this.accounts = accounts; this.movements = movements;
    }

    @Transactional
    public Account open(String id, String customerId, String currency, BigDecimal openingBalance) {
        if (accounts.existsById(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        return accounts.save(new Account(id, customerId, currency, openingBalance));
    }

    @Transactional(readOnly = true)
    public Account get(String id) {
        return accounts.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    @Transactional(readOnly = true)
    public List<AccountMovement> movements(String accountId) {
        get(accountId);
        return movements.findByAccountIdOrderByBookedAtDesc(accountId);
    }

    @Transactional
    public AccountMovement book(String accountId, String operationId, String customerId,
                                AccountMovement.Direction direction, BigDecimal amount) {
        Account account = accounts.findForUpdate(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        var existing = movements.findById(operationId);
        if (existing.isPresent()) {
            AccountMovement value = existing.get();
            if (!value.getAccountId().equals(accountId) || !value.getCustomerId().equals(customerId)
                || value.getDirection() != direction || value.getAmount().compareTo(amount) != 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Operation ID already used");
            }
            return value;
        }
        if (!account.getCustomerId().equals(customerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account owner mismatch");
        }
        try {
            account.apply(direction, amount);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage(), ex);
        }
        return movements.saveAndFlush(new AccountMovement(operationId, account, direction, amount));
    }
}
