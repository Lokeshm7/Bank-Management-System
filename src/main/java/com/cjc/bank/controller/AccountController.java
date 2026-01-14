package com.cjc.bank.controller;
import com.cjc.bank.model.*;
import java.util.List;
import com.cjc.bank.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cjc.bank.repository.*;
import com.cjc.bank.model.Account;
import com.cjc.bank.repository.AccountRepository;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    @Autowired
    private AccountRepository accountRepository;

    // 1) Create account
    @PostMapping
    public ResponseEntity<Account> create(@RequestBody Account account) {
        Account saved = accountRepository.save(account);
        return ResponseEntity.ok(saved);
    }

    // 2) Get all accounts
    @GetMapping
    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    // 3) Get account by id
    @GetMapping("/{id}")
    public ResponseEntity<Account> getById(@PathVariable Long id) {
        return accountRepository.findById(id)
                .map(ResponseEntity::ok)                    // 200 + body
                .orElse(ResponseEntity.notFound().build()); // 404 if id not found
    }

    // 4) Update account (PUT /accounts/{id})
    @PutMapping("/{id}")
    public ResponseEntity<Account> update(@PathVariable Long id,
                                          @RequestBody Account updated) {
        return accountRepository.findById(id)
                .map(existing -> {
                    existing.setHolderName(updated.getHolderName());
                    existing.setBalance(updated.getBalance());
                    Account saved = accountRepository.save(existing);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 5) Delete account (DELETE /accounts/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!accountRepository.existsById(id)) {
            // 404 – agar account nahi mila
            return ResponseEntity.notFound().build();
        }

        accountRepository.deleteById(id);   // record delete karo
        return ResponseEntity.noContent().build();  // 204 – success, body empty
    }


//6) Withdraw money
@PostMapping("/{id}/withdraw")
public ResponseEntity<?> withdraw(
     @PathVariable Long id,
     @RequestParam double amount) {

 return accountRepository.findById(id)
         .map(acc -> {

             if (acc.getBalance() < amount) {
                 return ResponseEntity
                         .badRequest()
                         .body("Insufficient balance!");
             }

             acc.setBalance(acc.getBalance() - amount);
             accountRepository.save(acc);

             return ResponseEntity.ok(acc);
         })
         .orElse(ResponseEntity.notFound().build());
}

@Autowired
private AccountService accountService;

@PostMapping("/{id}/deposit")
public Account deposit(@PathVariable Long id,
                       @RequestParam Double amount) {
    return accountService.deposit(id, amount);
}

@PostMapping("/transfer")
public String transfer(@RequestParam Long fromId,
                       @RequestParam Long toId,
                       @RequestParam Double amount) {
    accountService.transfer(fromId, toId, amount);
    return "Transfer successful";
    
}
@GetMapping("/{id}/transactions")
public List<Transaction> getTransactions(@PathVariable Long id) {
    return accountService.getTransactionHistory(id);
}


}
