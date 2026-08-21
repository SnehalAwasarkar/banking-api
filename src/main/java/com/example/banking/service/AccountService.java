package com.example.banking.service;

import com.example.banking.dto.AccountRequest;
import com.example.banking.entity.Account;
import com.example.banking.entity.AccountType;
import com.example.banking.entity.Customer;
import com.example.banking.exception.ResourceNotFoundException;
import com.example.banking.repository.AccountRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService customerService;

    public AccountService(AccountRepository accountRepository, CustomerService customerService) {
        this.accountRepository = accountRepository;
        this.customerService = customerService;
    }

    public Account create(AccountRequest request) {
        Customer customer = customerService.getById(request.customerId());
        AccountType type = parseType(request.type());
        Account account = new Account(customer, request.accountNumber(), type, request.balance());
        return accountRepository.save(account);
    }

    public Account getById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    public List<Account> listAll() {
        return accountRepository.findAll();
    }

    public Account update(Long id, AccountRequest request) {
        Account account = getById(id);
        Customer customer = customerService.getById(request.customerId());
        account.setCustomer(customer);
        account.setAccountNumber(request.accountNumber());
        account.setType(parseType(request.type()));
        account.setBalance(request.balance());
        return accountRepository.save(account);
    }

    public void delete(Long id) {
        Account account = getById(id);
        accountRepository.delete(account);
    }

    private AccountType parseType(String type) {
        try {
            return AccountType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid account type: " + type);
        }
    }
}
