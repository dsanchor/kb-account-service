package com.example.bank.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.bank.account.domain.AccountMovement;
import com.example.bank.account.service.AccountService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:accounts-test;DB_CLOSE_DELAY=-1")
class AccountServiceTest {
    @Autowired AccountService service;

    @Test
    void booksOnlyOnceAndRejectsConflictingReplay() {
        service.open("A100", "C100", "EUR", new BigDecimal("100.00"));
        service.book("A100", "op-1", "C100", AccountMovement.Direction.DEBIT, new BigDecimal("25.00"));
        service.book("A100", "op-1", "C100", AccountMovement.Direction.DEBIT, new BigDecimal("25.00"));
        assertThat(service.get("A100").getBalance()).isEqualByComparingTo("75.00");
        assertThat(service.movements("A100")).hasSize(1);
        assertThatThrownBy(() -> service.book("A100", "op-1", "C100", AccountMovement.Direction.DEBIT, new BigDecimal("30.00")))
            .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.book("A100", "op-2", "C100", AccountMovement.Direction.DEBIT, new BigDecimal("80.00")))
            .isInstanceOf(ResponseStatusException.class);
        assertThat(service.get("A100").getBalance()).isEqualByComparingTo("75.00");
    }
}
