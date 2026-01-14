package com.cjc.bank.service;

import com.cjc.bank.model.Account;
import com.cjc.bank.model.Transaction;
import com.cjc.bank.repository.AccountRepository;
import com.cjc.bank.repository.TransactionRepository;
import com.cjc.bank.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class AccountService {

	@Autowired
    private final AccountRepository accountRepo;
    private final TransactionRepository txnRepo;

    public AccountService(AccountRepository accountRepo, TransactionRepository txnRepo) {
        this.accountRepo = accountRepo;
        this.txnRepo = txnRepo;
    }

    // Deposit
    public Account deposit(Long id, Double amount) {
        Account acc = accountRepo.findById(id).orElseThrow();
        acc.setBalance(acc.getBalance() + amount);

        Transaction t = new Transaction();
        t.setToAccountId(id);
        t.setAmount(amount);
        t.setType("DEPOSIT");
        t.setTransactionTime(LocalDateTime.now());

        txnRepo.save(t);
        return accountRepo.save(acc);
    }

    // Transfer
    public void transfer(Long fromId, Long toId, Double amount) {
        Account from = accountRepo.findById(fromId).orElseThrow();
        Account to = accountRepo.findById(toId).orElseThrow();

        if (from.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        Transaction t = new Transaction();
        t.setFromAccountId(fromId);
        t.setToAccountId(toId);
        t.setAmount(amount);
        t.setType("TRANSFER");
        t.setTransactionTime(LocalDateTime.now());

        txnRepo.save(t);
        accountRepo.save(from);
        accountRepo.save(to);
    }
    public List<Transaction> getTransactionHistory(Long accountId) {
        return txnRepo
                .findByFromAccountIdOrToAccountId(accountId, accountId);
    }

}
