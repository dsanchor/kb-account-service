package com.example.bank.account.repository;

import com.example.bank.account.domain.AccountMovement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovementRepository extends JpaRepository<AccountMovement, String> {
    List<AccountMovement> findByAccountIdOrderByBookedAtDesc(String accountId);
}
