package com.accenture.mock.banking.service;

import com.accenture.mock.banking.dto.*;
import com.accenture.mock.banking.entity.*;
import com.accenture.mock.banking.exception.BankingException;
import com.accenture.mock.banking.repository.*;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class BankingService {
	private final AccountRepository accountRepository;
	private final BankTransactionRepository transactionRepository;

	public BankingService(AccountRepository accountRepository, BankTransactionRepository transactionRepository) {
		this.accountRepository = accountRepository;
		this.transactionRepository = transactionRepository;
	}

	// TODO 1: Create an account. Generate a unique 10-digit account number,
	// save the account, and create an OPENING transaction when initialDeposit > 0.
	public Account createAccount(CreateAccountRequest request) {
		String accno = String.valueOf(1000000000L + new Random().nextLong(9000000000L));

		Account acc = new Account();
		acc.setAccountNumber(accno);
		acc.setHolderName(request.getHolderName());
		acc.setBalance(request.getInitialDeposit());
		accountRepository.save(acc);
		if (request.getInitialDeposit().compareTo(BigDecimal.ZERO) < 0)
			throw new UnsupportedOperationException("Initial deposit should be greater than 0");
		else {
			BankTransaction bk = new BankTransaction();
			bk.setAccountNumber(accno);
			bk.setAmount(request.getInitialDeposit());
			bk.setType("OPENING");
			bk.setDescription("Opening account");
			transactionRepository.save(bk);
		}
		return acc;
	}

	// TODO 2: Find an account by account number. Throw BankingException
	// with "Account not found" when the account does not exist.
	public Account findAccount(String accountNumber) {
		Account acc = accountRepository.findByAccountNumber(accountNumber)
				.orElseThrow(() -> new BankingException("Account not found"));
		return acc;
	}


	// TODO 3: Deposit money. Increase balance and save a DEPOSIT transaction.
	public Account deposit(String accountNumber, MoneyRequest request) {
		Account acc = accountRepository.findByAccountNumber(accountNumber)
				.orElseThrow(() -> new BankingException("Account not found"));
		BigDecimal tot = acc.getBalance().add(request.getAmount());
		acc.setBalance(tot);
		accountRepository.save(acc);
		BankTransaction bk = new BankTransaction(accountNumber, "DEPOSIT", tot, "Deposit transaction");
		transactionRepository.save(bk);
		return acc;
	}

	// TODO 4: Withdraw money. Reject amount greater than balance with
	// "Insufficient balance", decrease balance, and save a WITHDRAW transaction.
	public Account withdraw(String accountNumber, MoneyRequest request) {
		Account acc = accountRepository.findByAccountNumber(accountNumber)
				.orElseThrow(() -> new BankingException("Account not found"));
		if (request.getAmount().compareTo(acc.getBalance()) > 0)
			throw new BankingException("Insufficient balance");
		else {
			BigDecimal tot = acc.getBalance().subtract(request.getAmount());
			acc.setBalance(tot);
			accountRepository.save(acc);
			BankTransaction bk = new BankTransaction(accountNumber, "WITHDRAW", tot, "Withdraw transaction");
			transactionRepository.save(bk);
		}
		return acc;
	}

	// TODO 5: Return only the current balance of the account.
	public BigDecimal getBalance(String accountNumber) {
		Account acc = accountRepository.findByAccountNumber(accountNumber)
				.orElseThrow(() -> new BankingException("Account not found"));
		BigDecimal amo=acc.getBalance();
		return amo;
	}

	
	// TODO 6: Transfer money atomically from one account to another.
	// Validate both accounts, reject insufficient balance, update both balances,
	// and create TRANSFER_OUT and TRANSFER_IN transactions.
	@Transactional
	public void transfer(TransferRequest request) {
		Account facc=accountRepository.findByAccountNumber(request.getFromAccount()).orElseThrow(()->new BankingException("Account not found"));
		Account tacc=accountRepository.findByAccountNumber(request.getToAccount()).orElseThrow(()->new BankingException("Account not found"));
		if(facc.getBalance().compareTo(request.getAmount())<0)
			throw new BankingException("Insufficient balance");
		facc.setBalance(facc.getBalance().subtract(request.getAmount()));
		tacc.setBalance(tacc.getBalance().add(request.getAmount()));
		accountRepository.save(facc);
		accountRepository.save(tacc);
		BankTransaction bk=new BankTransaction(request.getFromAccount(),"TRANSFER_OUT",facc.getBalance(),"Transferring amnt to another");
		BankTransaction bk1=new BankTransaction(request.getToAccount(),"TRANSFER_IN",tacc.getBalance(),"Transferring amnt from another");
		transactionRepository.save(bk);
		transactionRepository.save(bk1);
	}

	// TODO 7: Return transaction history for the supplied account number,
	// newest transaction first.
	public List<BankTransaction> getTransactions(String accountNumber) {
		List<BankTransaction> l=transactionRepository.findByAccountNumberOrderByTransactionTimeDesc(accountNumber);
		return l;
	}
}
