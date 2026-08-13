package com.accenture.mock.banking.repository;

import com.accenture.mock.banking.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findByAccountNumberOrderByTransactionTimeDesc(String accountNumber);
}
