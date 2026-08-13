package com.accenture.mock.banking.controller;

import com.accenture.mock.banking.dto.*;
import com.accenture.mock.banking.entity.*;
import com.accenture.mock.banking.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banking")
@CrossOrigin(origins = "http://localhost:5173")
public class BankingController {
    private final BankingService service;

    public BankingController(BankingService service) {
        this.service = service;
    }

    @PostMapping("/accounts")
    public ResponseEntity<Account> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAccount(request));
    }

    @GetMapping("/accounts/{accountNumber}")
    public Account findAccount(@PathVariable String accountNumber) {
        return service.findAccount(accountNumber);
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    public Account deposit(@PathVariable String accountNumber,
                           @Valid @RequestBody MoneyRequest request) {
        return service.deposit(accountNumber, request);
    }

    @PostMapping("/accounts/{accountNumber}/withdraw")
    public Account withdraw(@PathVariable String accountNumber,
                            @Valid @RequestBody MoneyRequest request) {
        return service.withdraw(accountNumber, request);
    }

    @GetMapping("/accounts/{accountNumber}/balance")
    public Map<String, Object> balance(@PathVariable String accountNumber) {
        BigDecimal balance = service.getBalance(accountNumber);
        return Map.of("accountNumber", accountNumber, "balance", balance);
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest request) {
        service.transfer(request);
        return ResponseEntity.ok("Transfer successful");
    }

    @GetMapping("/accounts/{accountNumber}/transactions")
    public List<BankTransaction> transactions(@PathVariable String accountNumber) {
        return service.getTransactions(accountNumber);
    }
}
