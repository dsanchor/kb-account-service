package com.example.bank.account.api;

import com.example.bank.account.domain.Account;
import com.example.bank.account.domain.AccountMovement;
import com.example.bank.account.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    public record OpenAccount(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String id,
                              @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String customerId,
                              @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
                              @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal openingBalance) {}
    public record BookMovement(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,80}") String operationId,
                               @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String customerId,
                               @NotNull AccountMovement.Direction direction,
                               @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount) {}
    private final AccountService service;
    public AccountController(AccountService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Account> open(@Valid @RequestBody OpenAccount request) {
        Account account = service.open(request.id(), request.customerId(), request.currency(), request.openingBalance());
        return ResponseEntity.created(URI.create("/api/v1/accounts/" + account.getId())).body(account);
    }
    @GetMapping("/{id}")
    public Account get(@PathVariable String id) { return service.get(id); }
    @GetMapping("/{id}/movements")
    public List<AccountMovement> movements(@PathVariable String id) { return service.movements(id); }
    @PostMapping("/{id}/movements")
    public AccountMovement book(@PathVariable String id, @Valid @RequestBody BookMovement request) {
        return service.book(id, request.operationId(), request.customerId(), request.direction(), request.amount());
    }
}
