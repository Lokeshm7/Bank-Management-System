package com.cjc.bank.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import com.cjc.bank.model.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
}

